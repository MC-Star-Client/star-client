package dev.performanceclient;

import dev.performanceclient.hud.ClientHud;
import dev.performanceclient.profile.PlatformInfo;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PerformanceClient implements ClientModInitializer {
    public static final String ID = "performanceclient";
    public static final String VERSION = "0.3.21-alpha";
    public static final Logger LOGGER = LoggerFactory.getLogger("StarClient");

    @Override
    public void onInitializeClient() {
        RuntimeController.INSTANCE.initialize();
        KeyBindings.register();
        VanillaCrosshairHider.install();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "overlay"), new ClientHud());
        ClientTickEvents.END_CLIENT_TICK.register(client -> RuntimeController.INSTANCE.onClientTick());

        PlatformInfo info = PlatformInfo.detect();
        LOGGER.info("StarClient {} geladen: {} / {} / {}", VERSION, info.os(), info.architecture(), info.windowSystem());
        LOGGER.info("HUD, CPS, Keystrokes, Crosshair und Menü aktiv.");
        LOGGER.info("Rechts-Shift: Menü · F9: Benchmark · F8: HUD ein/aus");
    }
}
