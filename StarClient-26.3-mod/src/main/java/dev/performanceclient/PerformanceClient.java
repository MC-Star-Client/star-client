package dev.performanceclient;

import dev.performanceclient.profile.PlatformInfo;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PerformanceClient implements ClientModInitializer {
    public static final String ID = "performanceclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);

    @Override
    public void onInitializeClient() {
        RuntimeController.INSTANCE.initialize();
        KeyBindings.register();
        VanillaCrosshairHider.install();
        PlatformInfo info = PlatformInfo.detect();
        LOGGER.info("PerformanceClient 0.3.20-alpha: {} / {} / {}", info.os(), info.architecture(), info.windowSystem());
        LOGGER.info("Client-Mod für Modpacks. FPS-HUD, CPS-Counter, Keystrokes, Benchmark-Funktionen aktiv.");
        LOGGER.info("Rechts Shift: Menü öffnen, F9: Benchmark starten (VANILLA/CLIENT Wechsel).");
    }
}
