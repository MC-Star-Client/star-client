package dev.performanceclient.benchmark;

public final class PhaseProfiler {
    public static final PhaseProfiler INSTANCE = new PhaseProfiler();

    public void startRun() { }
    public Snapshot finishRun() { return new Snapshot(0); }
    public void abortRun() { }

    public static final class Snapshot {
        private final int frames;
        public Snapshot(int frames) { this.frames = frames; }
        public int frames() { return frames; }
    }
}
