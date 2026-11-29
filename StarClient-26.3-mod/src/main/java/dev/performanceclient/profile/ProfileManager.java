package dev.performanceclient.profile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ProfileManager {
    private final Path profilesFile;
    private final Map<String, ProfileData> profiles = new LinkedHashMap<>();
    private String active = "auto";

    public ProfileManager(Path configDir) {
        this.profilesFile = configDir.resolve("performanceclient-profiles.properties");
    }

    public void initialize() {
        profiles.put("auto", new ProfileData("auto"));
        profiles.put("balanced", new ProfileData("balanced"));
        if (!Files.exists(profilesFile)) {
            save();
            return;
        }
        try {
            for (String raw : Files.readAllLines(profilesFile)) {
                String line = raw.trim();
                if (line.startsWith("active=")) {
                    String value = line.substring("active=".length()).trim();
                    if (!value.isEmpty()) active = value;
                } else if (line.startsWith("profile=")) {
                    String name = line.substring("profile=".length()).trim();
                    if (!name.isEmpty()) profiles.put(name, new ProfileData(name));
                }
            }
        } catch (IOException ignored) {
            // Corrupt or unreadable profile file: fall back to defaults.
        }
        profiles.putIfAbsent(active, new ProfileData(active));
    }

    public void select(String name) {
        if (name == null || name.isBlank()) name = "auto";
        active = name;
        profiles.putIfAbsent(name, new ProfileData(name));
        save();
    }

    public String activeName() {
        return active;
    }

    public void reload(PlatformInfo info, GpuIdentity gpu) {
        profiles.putIfAbsent(active, new ProfileData(active));
    }

    public void save() {
        StringBuilder sb = new StringBuilder();
        sb.append("active=").append(active).append('\n');
        for (String name : profiles.keySet()) {
            sb.append("profile=").append(name).append('\n');
        }
        try {
            Files.writeString(profilesFile, sb.toString());
        } catch (IOException ignored) {
            // Best effort: profiles are recreated on next start.
        }
    }
}
