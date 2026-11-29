package dev.performanceclient.gui;

import dev.performanceclient.PerformanceClient;
import dev.performanceclient.RuntimeController;
import dev.performanceclient.config.ClientPreferences;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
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
        // Initialize performance screen
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawString(PerformanceClient.LOGGER.getName(), 10, 10, 0xFFFFFF);
    }
}
