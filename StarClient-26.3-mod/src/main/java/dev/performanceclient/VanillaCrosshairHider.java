package dev.performanceclient;

import dev.performanceclient.pvp.CrosshairSettings;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

/** Wraps the vanilla crosshair HUD element so it can be hidden by the client. */
public final class VanillaCrosshairHider {
    private VanillaCrosshairHider() {}

    public static void install() {
        try {
            HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original ->
                (graphics, deltaTracker) -> {
                    if (!shouldHide()) original.extractRenderState(graphics, deltaTracker);
                });
            PerformanceClient.LOGGER.info("Vanilla crosshair wrapped (hidden while custom crosshair is active)");
        } catch (Throwable t) {
            PerformanceClient.LOGGER.warn("Could not wrap the vanilla crosshair HUD element", t);
        }
    }

    public static boolean shouldHide() {
        var prefs = RuntimeController.INSTANCE.preferences;
        return prefs != null && CrosshairSettings.on(prefs);
    }
}
