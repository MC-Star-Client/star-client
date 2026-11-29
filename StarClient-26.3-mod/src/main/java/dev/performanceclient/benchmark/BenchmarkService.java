package dev.performanceclient.benchmark;

import java.nio.file.*;
import java.util.*;

public final class BenchmarkService {
    public enum Mode { VANILLA, CLIENT }

    private final Path configDir;
    private final Path file;
    private Mode mode;
    private boolean running;
    private int warmupFrames;
    private int measuredFrames;
    private long startNanos;
    private int runNumber = 0;

    public BenchmarkService(Path configDir) {
        this.configDir = configDir;
        this.file = configDir.resolve("performanceclient-benchmark.csv");
    }

    public void begin(Mode mode, int warmupFrames) {
        this.mode = mode;
        this.warmupFrames = warmupFrames;
        this.measuredFrames = 0;
        this.running = true;
        this.startNanos = System.nanoTime();
    }

    public boolean running() {
        return running;
    }

    public boolean expired() {
        return running && System.nanoTime() - startNanos > 60_000_000_000L;
    }

    public void onFrame(long nanos, long cpuNanos) {
        if (!running) return;
        if (warmupFrames > 0) {
            warmupFrames--;
        } else {
            measuredFrames++;
        }
    }

    public int warmupRemaining() {
        return warmupFrames;
    }

    public int measuredFrames() {
        return measuredFrames;
    }

    public Mode mode() {
        return mode;
    }

    public int remainingSeconds() {
        long elapsed = System.nanoTime() - startNanos;
        return (int) ((60_000_000_000L - elapsed) / 1_000_000_000L);
    }

    public FrameRecorder.Result end(boolean automatic) {
        running = false;
        return new FrameRecorder.Result(0, 0, 0); // Placeholder
    }

    public Path file() {
        return file;
    }

    public int lastRunNumber() {
        return runNumber++;
    }

    public void cancel() {
        running = false;
    }
}
