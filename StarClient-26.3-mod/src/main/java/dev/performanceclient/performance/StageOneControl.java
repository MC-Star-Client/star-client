package dev.performanceclient.performance;

import dev.performanceclient.config.ClientPreferences;

public final class StageOneControl {
    public enum Mode { VANILLA, CLIENT }
    public enum Feature { REBUILD, ENTITY }

    public static final StageOneControl INSTANCE = new StageOneControl();
    private Mode mode = Mode.CLIENT;
    private volatile ClientPreferences preferences;

    private StageOneControl() {
        this.preferences = null; // Will be set by RuntimeController
    }

    public void configure(ClientPreferences preferences) {
        this.preferences = preferences;
    }

    public Mode mode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public boolean configured(Feature feature) {
        String key = "stage1." + feature.name().toLowerCase();
        String val = preferences != null ? preferences.get(key, "false") : "false";
        return Boolean.parseBoolean(val);
    }

    public void setConfigured(Feature feature, boolean configured) {
        String key = "stage1." + feature.name().toLowerCase();
        preferences.put(key, String.valueOf(configured));
    }

    public long hookCalls(Feature feature) {
        return 0; // Placeholder
    }

    public long appliedCalls(Feature feature) {
        return 0; // Placeholder
    }
}
