package dev.performanceclient.renderer.adapter;

public interface Minecraft263Adapter {
    DeviceDescriptor device();
    class DeviceDescriptor {
        private final String rawBackend;
        private final String vendor;
        private final String gpu;
        private final String driver;

        public DeviceDescriptor(String rawBackend, String vendor, String gpu, String driver) {
            this.rawBackend = rawBackend;
            this.vendor = vendor;
            this.gpu = gpu;
            this.driver = driver;
        }

        public String rawBackend() { return rawBackend; }
        public String vendor() { return vendor; }
        public String gpu() { return gpu; }
        public String driver() { return driver; }
    }
}
