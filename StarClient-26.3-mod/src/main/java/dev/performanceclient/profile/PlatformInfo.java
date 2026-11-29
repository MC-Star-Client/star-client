package dev.performanceclient.profile;

public final class PlatformInfo {
    public enum OS { MACOS, LINUX, WINDOWS, UNKNOWN }
    public enum Arch { X64, ARM64, UNKNOWN }
    public enum WindowSystem { WAYLAND, X11, WINDOWS, UNKNOWN }

    public OS os() { return detectOs(); }
    public Arch architecture() { return detectArch(); }
    public WindowSystem windowSystem() { return detectWindowSystem(); }

    private static OS detectOs() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("mac")) return OS.MACOS;
        if (os.contains("win")) return OS.WINDOWS;
        if (os.contains("linux")) return OS.LINUX;
        return OS.UNKNOWN;
    }

    private static Arch detectArch() {
        String arch = System.getProperty("os.arch").toLowerCase();
        if (arch.contains("aarch64") || arch.contains("arm64")) return Arch.ARM64;
        if (arch.contains("amd64") || arch.contains("x86_64")) return Arch.X64;
        return Arch.UNKNOWN;
    }

    private static WindowSystem detectWindowSystem() {
        String env = System.getenv("WAYLAND_DISPLAY");
        if (env != null && !env.isEmpty()) return WindowSystem.WAYLAND;
        env = System.getenv("DISPLAY");
        if (env != null && !env.isEmpty()) return WindowSystem.X11;
        return WindowSystem.UNKNOWN;
    }

    public static PlatformInfo detect() {
        return new PlatformInfo();
    }
}
