package dev.performanceclient.pvp;

import dev.performanceclient.config.ClientPreferences;

public final class CrosshairSettings {
    public static boolean on(ClientPreferences prefs) {
        return prefs.enabled("crosshair.on", true);
    }
}
