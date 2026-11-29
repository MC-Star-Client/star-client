package dev.performanceclient.gui;

import dev.performanceclient.RuntimeController;
import dev.performanceclient.config.ClientPreferences;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PerformanceScreen extends Screen {
    private final Screen parent;
    private final RuntimeController runtime = RuntimeController.INSTANCE;

    public PerformanceScreen(Screen parent) {
        super(Component.literal("Performance Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // No widgets yet: the HUD layer draws the live values.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(this.font, "Performance Client | " + runtime.profileName(), 10, 10, 0xFFFFFF);
        graphics.text(this.font, "FPS: " + runtime.hudText(), 10, 22, 0xFFFFFF);
        graphics.text(this.font, "CPS: " + runtime.cpsText(), 10, 34, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    public RuntimeController runtime() {
        return runtime;
    }

    public static boolean globalVanillaDesign() {
        return false;
    }

    public static int hudStripeArgb(ClientPreferences prefs) {
        return prefs.integer("hud.stripe.argb", 0x5533AAFF);
    }

    public static int hudBackgroundArgb(ClientPreferences prefs) {
        return prefs.integer("hud.bg.argb", 0x66000000);
    }

    public static int cpsBackgroundArgb(ClientPreferences prefs) {
        return prefs.integer("cps.bg.argb", 0x66000000);
    }

    public static int cpsStripeArgb(ClientPreferences prefs) {
        return prefs.integer("cps.stripe.argb", 0x5533AAFF);
    }

    public static int modBackgroundArgb(ClientPreferences prefs, String module) {
        return prefs.integer(module + ".bg.argb", 0x66000000);
    }

    public static int modStripeArgb(ClientPreferences prefs, String module) {
        return prefs.integer(module + ".stripe.argb", 0x5533AAFF);
    }
}
