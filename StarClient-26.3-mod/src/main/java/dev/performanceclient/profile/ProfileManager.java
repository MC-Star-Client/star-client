package dev.performanceclient.profile;

import java.nio.file.*;
import java.io.*;
import java.util.*;

public final class ProfileManager {
    private final Path configDir;
    private final Path profilesFile;
    private final Map<String, ProfileData> profiles = new LinkedHashMap<>();
    private String active = "auto";

    public ProfileManager(Path configDir) {
        this.configDir = configDir;
        this.profilesFile = configDir.resolve("performanceclient-profiles.json");
    }

    public void initialize() {
        if (!Files.exists(profilesFile)) {
            try {
                Files.createFile(profilesFile);
                Files.writeString(profilesFile, "{}");
            } catch (IOException e) { }
        }
        try {
            String content = Files.readString(profilesFile);
            if (content.isBlank()) return;
            // Simple parsing
            JSONObject json = new JSONObject(content);
            active = json.optString("active", "auto");
            JSONArray arr = json.optJSONArray("profiles");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    String name = arr.getString(i);
                    profiles.put(name, new ProfileData(name));
                }
            }
        } catch (Exception e) { }
        // Default profiles
        if (!profiles.containsKey("auto")) profiles.put("auto", new ProfileData("auto"));
        if (!profiles.containsKey("balanced")) profiles.put("balanced", new ProfileData("balanced"));
    }

    public void select(String name) {
        active = name;
        save();
    }

    public String activeName() {
        return active;
    }

    public void reload(PlatformInfo info, GpuIdentity gpu) {
        if (!profiles.containsKey(active)) {
            profiles.put(active, new ProfileData(active));
        }
    }

    public void save() {
        try {
            JSONObject json = new JSONObject();
            json.put("active", active);
            JSONArray arr = new JSONArray();
            for (String name : profiles.keySet()) {
                arr.put(name);
            }
            json.put("profiles", arr);
            Files.writeString(profilesFile, json.toString());
        } catch (IOException e) { }
    }

    private static class JSONObject {
        private final Map<String, Object> map = new LinkedHashMap<>();
        public void put(String key, Object value) { map.put(key, value); }
        public String optString(String key, String def) {
            Object v = map.get(key);
            return v == null ? def : v.toString();
        }
        public JSONArray optJSONArray(String key) {
            Object v = map.get(key);
            return v instanceof JSONArray ? (JSONArray) v : null;
        }
        public String toString() {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> e : map.entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append("\"").append(e.getKey()).append("\":");
                Object val = e.getValue();
                if (val instanceof String) {
                    sb.append("\"").append(val).append("\"");
                } else if (val instanceof JSONArray) {
                    sb.append(val.toString());
                } else {
                    sb.append(val);
                }
            }
            sb.append("}");
            return sb.toString();
        }
    }

    private static class JSONArray {
        private final List<Object> list = new ArrayList<>();
        public void put(Object value) { list.add(value); }
        public int length() { return list.size(); }
        public String getString(int index) { return list.get(index).toString(); }
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                Object v = list.get(i);
                if (v instanceof String) sb.append("\"").append(v).append("\"");
                else sb.append(v.toString());
            }
            sb.append("]");
            return sb.toString();
        }
    }
}
