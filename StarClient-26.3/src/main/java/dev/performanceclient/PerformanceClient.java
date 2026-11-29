package dev.performanceclient;
import dev.performanceclient.profile.PlatformInfo;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public final class PerformanceClient implements ClientModInitializer {
    public static final String ID="performanceclient";
    public static final String VERSION="0.4.0-ALPHA";
    public static final Logger LOGGER=LoggerFactory.getLogger("StarClient");
    @Override public void onInitializeClient(){
        RuntimeController.INSTANCE.initialize();
        KeyBindings.register();
        VanillaCrosshairHider.install();
        PlatformInfo info=PlatformInfo.detect();
        LOGGER.info("StarClient {} geladen: {} / {} / {}",VERSION,info.os(),info.architecture(),info.windowSystem());
        LOGGER.info("Glas-Design, HUD, CPS, Keystrokes, Crosshair und Benchmark aktiv.");
        LOGGER.info("Rechts-Shift: Client-Menue, F8: HUD-Menue, F9: Benchmark");
    }
}
