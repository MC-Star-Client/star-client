package dev.performanceclient;

import dev.performanceclient.benchmark.BenchmarkService;
import dev.performanceclient.benchmark.FrameRecorder;
import dev.performanceclient.config.ClientPreferences;
import dev.performanceclient.gui.PerformanceScreen;
import dev.performanceclient.hud.FrametimeGraph;
import dev.performanceclient.profile.GpuIdentity;
import dev.performanceclient.profile.PlatformInfo;
import dev.performanceclient.profile.ProfileManager;
import dev.performanceclient.pvp.ClickCounter;
import dev.performanceclient.renderer.adapter.ConservativeMinecraft263Adapter;
import dev.performanceclient.renderer.adapter.Minecraft263Adapter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;
import java.util.Locale;

public final class RuntimeController {
    public static final RuntimeController INSTANCE = new RuntimeController();

    private static final int WARMUP_SECONDS = 5;
    private static final int MEASURE_SECONDS = 30;

    private final Minecraft263Adapter adapter = new ConservativeMinecraft263Adapter();
    private final Path config = FabricLoader.getInstance().getConfigDir();
    public final ProfileManager profiles = new ProfileManager(config);
    public final ClientPreferences preferences = new ClientPreferences(config);
    public final BenchmarkService benchmark = new BenchmarkService(config);
    public final FrametimeGraph graph = new FrametimeGraph();

    private final ClickCounter cpsLeft = new ClickCounter();
    private final ClickCounter cpsRight = new ClickCounter();

    private boolean initialized;
    private boolean cpsLeftDown, cpsRightDown, cpsPollFailed;
    private BenchmarkService.Mode nextBenchMode = BenchmarkService.Mode.VANILLA;
    private volatile String benchmarkHudText = "";
    private long benchmarkHudUntilNanos;
    private long hudFrames;
    private FrameRecorder.Result lastResult;

    private RuntimeController() {}

    public void initialize() {
        if (initialized) return;
        initialized = true;
        preferences.load();
        profiles.initialize();
        profiles.select(preferences.get("profile", "auto"));
        profiles.reload(PlatformInfo.detect(), GpuIdentity.from(adapter.device()));
    }

    /** Called once per client tick from Fabric's tick event. */
    public void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (KeyBindings.consumeMenu()) toggleClientMenu();
        if (KeyBindings.consumeBenchmark()) toggleBenchmark();
        if (KeyBindings.consumeHud()) toggleHud();
        pollClicks(mc);
    }

    /** Called once per rendered frame from the HUD element. */
    public void onHudFrame() {
        Minecraft mc = Minecraft.getInstance();
        double millis = mc.getFrameTimeNs() / 1_000_000.0;
        if (millis <= 0) {
            int fps = mc.getFps();
            millis = fps > 0 ? 1000.0 / fps : 0;
        }
        graph.record(millis);
        benchmark.onFrame(millis);
        pollClicks(mc);

        if (++hudFrames == 1) {
            Minecraft263Adapter.DeviceDescriptor d = adapter.device();
            PerformanceClient.LOGGER.info("GPU backend={} vendor={} renderer={} driver={}",
                d.rawBackend(), d.vendor(), d.gpu(), d.driver());
        }
        if (benchmark.running()) {
            updateBenchmarkHudText();
            if (benchmark.expired()) finishBenchmark(true);
        }
    }

    public Minecraft263Adapter.DeviceDescriptor device() {
        return adapter.device();
    }

    public String profileName() {
        return profiles.activeName();
    }

    // ---------------------------------------------------------------- HUD ----

    public String hudMode() {
        String mode = preferences.get("hud.mode", "");
        if (mode.equals("simple") || mode.equals("true") || mode.equals("false")) return mode;
        return preferences.enabled("hud", true) ? "true" : "false";
    }

    public String hudModeLabel() {
        return switch (hudMode()) {
            case "simple" -> "Simple";
            case "true" -> "Voll";
            default -> "Aus";
        };
    }

    public void cycleHudMode() {
        preferences.put("hud.mode", switch (hudMode()) {
            case "simple" -> "true";
            case "true" -> "false";
            default -> "simple";
        });
    }

    public void toggleHud() {
        String mode = hudMode();
        if (mode.equals("false")) {
            String last = preferences.get("hud.mode.last", "true");
            preferences.put("hud.mode", last.equals("simple") ? "simple" : "true");
        } else {
            preferences.put("hud.mode.last", mode);
            preferences.put("hud.mode", "false");
        }
    }

    public boolean hudStripeOn() {
        return preferences.enabled("hud.stripe.on", true);
    }

    public void toggleHudStripe() {
        preferences.toggle("hud.stripe.on", true);
    }

    public boolean hudBackgroundOn() {
        return preferences.enabled("hud.bg.on", true);
    }

    public void toggleHudBackground() {
        preferences.toggle("hud.bg.on", true);
    }

    public boolean hudDetailFull() {
        String mode = hudMode();
        if (mode.equals("false")) mode = preferences.get("hud.mode.last", "true");
        return !mode.equals("simple");
    }

    // ---------------------------------------------------------------- CPS ----

    private void pollClicks(Minecraft mc) {
        if (cpsPollFailed) return;
        try {
            boolean left = false, right = false;
            if (mc.gui.screen() == null && mc.player != null) {
                left = mc.options.keyAttack.isDown();
                right = mc.options.keyUse.isDown();
            }
            long now = System.nanoTime();
            if (left && !cpsLeftDown) cpsLeft.click(now);
            if (right && !cpsRightDown) cpsRight.click(now);
            cpsLeftDown = left;
            cpsRightDown = right;
        } catch (Throwable t) {
            cpsPollFailed = true;
            PerformanceClient.LOGGER.warn("CPS counting disabled: {}", t.toString());
        }
    }

    public boolean cpsOn() {
        return preferences.enabled("cps.on", true);
    }

    public void toggleCps() {
        preferences.toggle("cps.on", true);
    }

    public boolean cpsDetailFull() {
        return preferences.enabled("cps.detail.full", false);
    }

    public int cpsLeft() {
        return cpsLeft.cps(System.nanoTime());
    }

    public String cpsText() {
        if (!cpsOn()) return "";
        long now = System.nanoTime();
        int left = cpsLeft.cps(now);
        return cpsDetailFull() ? left + " | " + cpsRight.cps(now) + " CPS" : left + " CPS";
    }

    // ---------------------------------------------------------- Keystrokes ----

    public boolean keysOn() {
        return preferences.enabled("keys.on", true);
    }

    public void toggleKeys() {
        preferences.toggle("keys.on", true);
    }

    public boolean keysDetailFull() {
        return preferences.enabled("keys.detail.full", false);
    }

    public void toggleKeysDetail() {
        preferences.toggle("keys.detail.full", false);
    }

    // ----------------------------------------------------------- Crosshair ----

    public boolean crosshairOn() {
        return dev.performanceclient.pvp.CrosshairSettings.on(preferences);
    }

    public void toggleCrosshair() {
        preferences.toggle("crosshair.on", true);
    }

    // ----------------------------------------------------------- Benchmark ----

    public boolean benchmarkRunning() {
        return benchmark.running();
    }

    public String benchmarkHudText() {
        return benchmark.running() || System.nanoTime() < benchmarkHudUntilNanos
            ? benchmarkHudText : "";
    }

    public String benchmarkStateLabel() {
        if (benchmark.running()) {
            int left = benchmark.remainingSeconds();
            int warmup = benchmark.warmupRemainingSeconds();
            return String.format(Locale.ROOT, "läuft · %02d:%02d · %s",
                left / 60, left % 60, warmup > 0 ? "Warmup" : benchmark.measuredFrames() + " Frames");
        }
        return lastResult == null ? "bereit" : lastSummary();
    }

    public String lastSummary() {
        if (lastResult == null) return "noch keine Messung";
        return String.format(Locale.ROOT, "%.0f FPS Ø · 1%% %.0f · P99 %.1f ms",
            lastResult.avgFps(), lastResult.onePercentLow(), lastResult.p99Ms());
    }

    public double benchmarkProgress() {
        if (!benchmark.running()) return 0;
        int total = WARMUP_SECONDS + MEASURE_SECONDS;
        return 1.0 - (benchmark.remainingSeconds() / (double) total);
    }

    public void toggleBenchmark() {
        if (benchmark.running()) {
            finishBenchmark(false);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            showBenchmarkMessage("Benchmark braucht eine geladene Welt", 6);
            return;
        }
        try {
            benchmark.begin(nextBenchMode, WARMUP_SECONDS, MEASURE_SECONDS);
            showBenchmarkMessage(String.format(Locale.ROOT,
                "Benchmark %s · %ds Warmup · %ds Messung", nextBenchMode, WARMUP_SECONDS, MEASURE_SECONDS), 5);
        } catch (IllegalStateException ex) {
            showBenchmarkMessage("Benchmark nicht gestartet: " + ex.getMessage(), 6);
        }
    }

    private void updateBenchmarkHudText() {
        benchmarkHudText = String.format(Locale.ROOT, "BENCHMARK %s · %s · %02d:%02d",
            benchmark.mode(),
            benchmark.warmupRemainingSeconds() > 0
                ? "Warmup " + benchmark.warmupRemainingSeconds() + "s"
                : benchmark.measuredFrames() + " Frames",
            benchmark.remainingSeconds() / 60, benchmark.remainingSeconds() % 60);
        benchmarkHudUntilNanos = System.nanoTime() + 1_000_000_000L;
    }

    private void finishBenchmark(boolean automatic) {
        if (!benchmark.running()) return;
        BenchmarkService.Mode finishedMode = benchmark.mode();
        try {
            lastResult = benchmark.end(automatic);
            nextBenchMode = finishedMode == BenchmarkService.Mode.VANILLA
                ? BenchmarkService.Mode.CLIENT : BenchmarkService.Mode.VANILLA;
            showBenchmarkMessage(String.format(Locale.ROOT, "BENCHMARK SAVED · %.0f FPS Ø · 1%% %.0f",
                lastResult.avgFps(), lastResult.onePercentLow()), 8);
            PerformanceClient.LOGGER.info("Benchmark saved to {}: {}", benchmark.file(), lastSummary());
        } catch (Exception ex) {
            showBenchmarkMessage("Benchmark fehlgeschlagen: " + shortError(ex), 8);
            PerformanceClient.LOGGER.warn("Benchmark failed", ex);
        }
    }

    private void showBenchmarkMessage(String message, int seconds) {
        benchmarkHudText = message;
        benchmarkHudUntilNanos = System.nanoTime() + seconds * 1_000_000_000L;
        PerformanceClient.LOGGER.info("Benchmark status: {}", message);
    }

    private static String shortError(Exception ex) {
        String message = ex.getMessage();
        return message == null ? ex.getClass().getSimpleName() : message;
    }

    // ---------------------------------------------------------------- Menu ----

    public boolean clientMenuOpen() {
        return Minecraft.getInstance().gui.screen() instanceof dev.performanceclient.gui.GlassClientMenuScreen;
    }

    public void toggleClientMenu() {
        Minecraft mc = Minecraft.getInstance();
        Screen current = mc.gui.screen();
        if (current instanceof dev.performanceclient.gui.GlassClientMenuScreen menu) {
            menu.onClose();
        } else {
            mc.gui.setScreen(new dev.performanceclient.gui.GlassClientMenuScreen(current));
        }
    }

    public void openClientMenu() {
        Minecraft mc = Minecraft.getInstance();
        mc.gui.setScreen(new dev.performanceclient.gui.GlassClientMenuScreen(mc.gui.screen()));
    }

    public void openMenu() {
        Minecraft mc = Minecraft.getInstance();
        mc.gui.setScreen(new PerformanceScreen(mc.gui.screen()));
    }

    public void chooseProfile(String name) {
        preferences.put("profile", name);
        profiles.select(name);
        profiles.reload(PlatformInfo.detect(), GpuIdentity.from(adapter.device()));
    }
}
