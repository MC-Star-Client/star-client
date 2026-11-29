package dev.performanceclient.benchmark;

public final class FrameRecorder {
    public static final class Result {
        private final double avgFps;
        private final double onePercentLow;
        private final double p99Ms;

        public Result(double avgFps, double onePercentLow, double p99Ms) {
            this.avgFps = avgFps;
            this.onePercentLow = onePercentLow;
            this.p99Ms = p99Ms;
        }

        public double avgFps() { return avgFps; }
        public double onePercentLow() { return onePercentLow; }
        public double p99Ms() { return p99Ms; }
    }
}
