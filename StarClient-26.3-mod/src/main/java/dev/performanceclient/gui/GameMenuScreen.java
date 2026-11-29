package dev.performanceclient.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GameMenuScreen extends Screen {
    public GameMenuScreen(Screen parent) {
        super(Component.literal("Game Menu"));
    }

    @Override
    protected void init() {
        // Initialize game menu screen
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
