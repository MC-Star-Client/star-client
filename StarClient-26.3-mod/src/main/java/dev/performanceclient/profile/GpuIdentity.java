package dev.performanceclient.profile;

public final class GpuIdentity {
    private final String backend;
    private final String vendor;
    private final String gpu;
    private final String driver;

    public GpuIdentity(String backend, String vendor, String gpu, String driver) {
        this.backend = backend;
        this.vendor = vendor;
        this.gpu = gpu;
        this.driver = driver;
    }

    public static GpuIdentity from(dev.performanceclient.renderer.adapter.Minecraft263Adapter.DeviceDescriptor d) {
        return new GpuIdentity(d.rawBackend(), d.vendor(), d.gpu(), d.driver());
    }

    public String backend() { return backend; }
    public String vendor() { return vendor; }
    public String gpu() { return gpu; }
    public String driver() { return driver; }
}
