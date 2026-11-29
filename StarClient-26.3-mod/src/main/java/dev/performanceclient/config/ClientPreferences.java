package dev.performanceclient.config;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class ClientPreferences {
    private final Path file;
    private final Map<String, String> values = new LinkedHashMap<>();

    public ClientPreferences(Path configDir) {
        this.file = configDir.resolve("performanceclient-preferences.json");
    }

    public void load() {
        if (!Files.exists(file)) return;
        try {
            String content = Files.readString(file);
            if (content.isBlank()) return;
            // Simple key=value parsing (legacy)
            try (StringReader sr = new StringReader(content)) {
                BufferedReader br = new BufferedReader(sr);
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    int idx = line.indexOf('=');
                    if (idx < 0) continue;
                    String key = line.substring(0, idx).trim();
                    String value = line.substring(idx + 1).trim();
                    if (!key.isEmpty()) values.put(key, value);
                }
            }
        } catch (IOException e) {
            // Ignore corrupt preferences
        }
    }

    public void save() {
        try {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> e : values.entrySet()) {
                sb.append(e.getKey()).append('=').append(e.getValue()).append('\n');
            }
            Files.writeString(file, sb.toString());
        } catch (IOException e) {
            // Ignore
        }
    }

    public String get(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    public void put(String key, String value) {
        values.put(key, value);
        save();
    }

    public boolean enabled(String key, boolean defaultValue) {
        String v = values.get(key);
        if (v == null) return defaultValue;
        return !v.equals("false");
    }

    public void toggle(String key, boolean defaultValue) {
        boolean current = enabled(key, defaultValue);
        put(key, String.valueOf(!current));
    }

    public int integer(String key, int defaultValue) {
        String v = values.get(key);
        if (v == null) return defaultValue;
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
