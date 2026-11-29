package dev.performanceclient.gui;

import net.minecraft.client.gui.screens.Screen;

/** Settings screen: same layout as the client menu, used by the "openMenu" path. */
public final class PerformanceScreen extends GlassClientMenuScreen {
    public PerformanceScreen(Screen parent) {
        super(parent, "StarClient Einstellungen");
    }
}
