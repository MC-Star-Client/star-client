package dev.performanceclient.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Lightweight client menu opened by RuntimeController with the Right Shift key.
 */
public final class GlassClientMenuScreen extends Screen {
    private final Screen parent;

    public GlassClientMenuScreen(Screen parent) {
        super(Component.literal("StarClient"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Nothing to lay out yet.
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
