package dev.performanceclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/** Client keybindings, registered through the Fabric key mapping API. */
public final class KeyBindings {
    private static KeyMapping menu;
    private static KeyMapping benchmark;
    private static KeyMapping hud;

    private KeyBindings() {}

    public static void register() {
        menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.starclient.menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        benchmark = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.starclient.benchmark", InputConstants.KEY_F9, KeyMapping.Category.MISC));
        hud = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.starclient.hud", InputConstants.KEY_F8, KeyMapping.Category.MISC));
        PerformanceClient.LOGGER.info("Keybindings registered: Right Shift (menu), F9 (benchmark), F8 (HUD)");
    }

    public static boolean consumeMenu() {
        return menu != null && menu.consumeClick();
    }

    public static boolean consumeBenchmark() {
        return benchmark != null && benchmark.consumeClick();
    }

    public static boolean consumeHud() {
        return hud != null && hud.consumeClick();
    }
}
