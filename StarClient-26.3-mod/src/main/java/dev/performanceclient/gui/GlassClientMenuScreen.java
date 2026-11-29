package dev.performanceclient.gui;

import dev.performanceclient.RuntimeController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * The StarClient client menu: module toggles on the left, live status on the
 * right. Opened with Right Shift (or F8 is the HUD toggle).
 */
public class GlassClientMenuScreen extends Screen {
    private static final int ACCENT = 0xFF4CC2FF;
    private static final int TEXT = 0xFFE8F1FA;
    private static final int MUTED = 0xFF8FA3B8;
    private static final int PANEL = 0xF00B1220;
    private static final int PANEL_BORDER = 0x554CC2FF;
    private static final int DIVIDER = 0x33FFFFFF;
    private static final int GOOD = 0xFF4ADE80;

    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 236;

    protected final Screen parent;
    protected final RuntimeController runtime = RuntimeController.INSTANCE;

    private Button hudButton;
    private Button cpsButton;
    private Button keysButton;
    private Button crosshairButton;
    private Button boxButton;
    private Button benchmarkButton;

    public GlassClientMenuScreen(Screen parent) {
        this(parent, "StarClient");
    }

    protected GlassClientMenuScreen(Screen parent, String title) {
        super(Component.literal(title));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int px = this.width / 2 - PANEL_WIDTH / 2;
        int py = this.height / 2 - PANEL_HEIGHT / 2;
        int x = px + 16;
        int y = py + 56;
        int w = 154;
        int h = 20;

        hudButton = addButton(x, y, w, h, "", () -> {
            runtime.cycleHudMode();
            refreshLabels();
        });
        cpsButton = addButton(x, y + 25, w, h, "", () -> {
            runtime.toggleCps();
            refreshLabels();
        });
        keysButton = addButton(x, y + 50, w, h, "", () -> {
            runtime.toggleKeys();
            refreshLabels();
        });
        crosshairButton = addButton(x, y + 75, w, h, "", () -> {
            runtime.toggleCrosshair();
            refreshLabels();
        });
        boxButton = addButton(x, y + 100, w, h, "", () -> {
            runtime.toggleHudBackground();
            refreshLabels();
        });
        benchmarkButton = addButton(x, y + 125, w, h, "", () -> {
            runtime.toggleBenchmark();
            refreshLabels();
        });
        addButton(px + 190, py + PANEL_HEIGHT - 30, 154, h, "Menü schließen", this::onClose);
        refreshLabels();
    }

    private Button addButton(int x, int y, int width, int height, String label, Runnable action) {
        Button button = Button.builder(Component.literal(label), b -> action.run())
            .bounds(x, y, width, height)
            .build();
        return addRenderableWidget(button);
    }

    private void refreshLabels() {
        if (hudButton != null) hudButton.setMessage(Component.literal("HUD: " + runtime.hudModeLabel()));
        if (cpsButton != null) cpsButton.setMessage(Component.literal("CPS-Counter: " + onOff(runtime.cpsOn())));
        if (keysButton != null) keysButton.setMessage(Component.literal("Keystrokes: " + onOff(runtime.keysOn())));
        if (crosshairButton != null)
            crosshairButton.setMessage(Component.literal("Crosshair: " + onOff(runtime.crosshairOn())));
        if (boxButton != null) boxButton.setMessage(Component.literal("HUD-Box: " + onOff(runtime.hudBackgroundOn())));
        if (benchmarkButton != null)
            benchmarkButton.setMessage(Component.literal(runtime.benchmarkRunning()
                ? "Benchmark stoppen" : "Benchmark starten"));
    }

    private static String onOff(boolean value) {
        return value ? "AN" : "AUS";
    }

    @Override
    public void tick() {
        refreshLabels();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Own backdrop is drawn in extractRenderState.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int px = cx - PANEL_WIDTH / 2;
        int py = this.height / 2 - PANEL_HEIGHT / 2;

        graphics.fill(0, 0, this.width, this.height, 0xC4060B12);
        graphics.fill(px, py, px + PANEL_WIDTH, py + PANEL_HEIGHT, PANEL);
        graphics.fill(px, py, px + PANEL_WIDTH, py + 3, ACCENT);
        graphics.outline(px, py, px + PANEL_WIDTH, py + PANEL_HEIGHT, PANEL_BORDER);

        graphics.centeredText(this.font, Component.literal("STARCLIENT"), cx, py + 13, ACCENT);
        graphics.centeredText(this.font, Component.literal("Fabric 26.3  ·  v" + dev.performanceclient.PerformanceClient.VERSION),
            cx, py + 26, MUTED);

        graphics.text(this.font, "MODULE", px + 16, py + 43, MUTED);
        graphics.text(this.font, "STATUS", px + 190, py + 43, MUTED);
        graphics.fill(px + 182, py + 56, px + 183, py + PANEL_HEIGHT - 36, DIVIDER);

        drawStatus(graphics, px + 190, py + 60);

        graphics.centeredText(this.font, Component.literal("Rechts-Shift oder ESC schließt das Menü"),
            cx, py + PANEL_HEIGHT - 14, MUTED);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawStatus(GuiGraphicsExtractor g, int x, int y) {
        float fps = runtime.graph.averageFps();
        if (fps <= 0 && this.minecraft != null) fps = this.minecraft.getFps();
        String fpsLine = String.format(Locale.ROOT, "%.0f FPS  ·  %.1f ms", fps, runtime.graph.lastMs());

        g.text(this.font, fpsLine, x, y, TEXT);
        g.text(this.font, "CPS: " + runtime.cpsText(), x, y + 12, TEXT);
        g.text(this.font, "Profil: " + runtime.profileName(), x, y + 24, TEXT);
        g.text(this.font, "Benchmark: " + runtime.benchmarkStateLabel(), x, y + 36, MUTED);

        int barY = y + 56;
        g.fill(x, barY, x + 154, barY + 6, 0x66000000);
        if (runtime.benchmarkRunning()) {
            int filled = (int) (154 * Math.max(0, Math.min(1, runtime.benchmarkProgress())));
            g.fill(x, barY, x + filled, barY + 6, ACCENT);
        } else if (runtime.lastSummary() != null) {
            g.fill(x, barY, x + 154, barY + 6, 0x334ADE80);
        }

        g.text(this.font, "F9 = Benchmark  ·  F8 = HUD", x, y + 78, MUTED);
        g.text(this.font, "Rechts-Shift = Menü", x, y + 90, MUTED);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
