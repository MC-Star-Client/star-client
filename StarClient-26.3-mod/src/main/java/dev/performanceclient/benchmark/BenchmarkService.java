package dev.performanceclient.benchmark;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Measures real in-game frame times after a warmup and exports the result. */
public final class BenchmarkService {
    public enum Mode { VANILLA, CLIENT }

    private final Path file;
    private final List<Double> samples = new ArrayList<>();
    private Mode mode = Mode.VANILLA;
    private boolean running;
    private long startNanos;
    private long warmupNanos;
    private long durationNanos;
    private int runNumber;

    public BenchmarkService(Path configDir) {
        this.file = configDir.resolve("starclient-benchmark.csv");
    }

    public void begin(Mode mode, int warmupSeconds, int measureSeconds) {
        if (running) throw new IllegalStateException("Benchmark läuft bereits");
        this.mode = mode;
        this.samples.clear();
        this.warmupNanos = warmupSeconds * 1_000_000_000L;
        this.durationNanos = measureSeconds * 1_000_000_000L;
        this.startNanos = System.nanoTime();
        this.running = true;
    }

    public boolean running() {
        return running;
    }

    public Mode mode() {
        return mode;
    }

    public void onFrame(double millis) {
        if (!running || millis <= 0) return;
        if (System.nanoTime() - startNanos < warmupNanos) return;
        samples.add(millis);
    }

    public int warmupRemainingSeconds() {
        if (!running) return 0;
        long left = warmupNanos - (System.nanoTime() - startNanos);
        return left <= 0 ? 0 : (int) Math.ceil(left / 1_000_000_000.0);
    }

    public int remainingSeconds() {
        if (!running) return 0;
        long left = warmupNanos + durationNanos - (System.nanoTime() - startNanos);
        return left <= 0 ? 0 : (int) Math.ceil(left / 1_000_000_000.0);
    }

    public boolean expired() {
        return running && System.nanoTime() - startNanos > warmupNanos + durationNanos;
    }

    public int measuredFrames() {
        return samples.size();
    }

    public FrameRecorder.Result end(boolean automatic) throws IOException {
        running = false;
        if (samples.isEmpty()) throw new IllegalStateException("Keine Frames gemessen");

        double totalMs = 0;
        for (double ms : samples) totalMs += ms;
        double avgMs = totalMs / samples.size();
        double avgFps = 1000.0 / avgMs;

        List<Double> sorted = new ArrayList<>(samples);
        sorted.sort(Double::compare);
        double p99Ms = sorted.get(Math.min(sorted.size() - 1, (int) Math.floor(sorted.size() * 0.99)));
        int worstCount = Math.max(1, (int) Math.ceil(sorted.size() * 0.01));
        double worstSum = 0;
        for (int i = sorted.size() - worstCount; i < sorted.size(); i++) worstSum += sorted.get(i);
        double onePercentLow = 1000.0 / (worstSum / worstCount);

        FrameRecorder.Result result = new FrameRecorder.Result(avgFps, onePercentLow, p99Ms);
        write(result, automatic);
        return result;
    }

    private void write(FrameRecorder.Result result, boolean automatic) throws IOException {
        Files.createDirectories(file.getParent());
        boolean fresh = !Files.exists(file);
        try (BufferedWriter writer = Files.newBufferedWriter(file,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (fresh) {
                writer.write("run,mode,auto,frames,avg_fps,one_percent_low_fps,p99_ms\n");
            }
            writer.write(String.format(Locale.ROOT, "%d,%s,%s,%d,%.2f,%.2f,%.2f%n",
                runNumber++, mode, automatic, samples.size(),
                result.avgFps(), result.onePercentLow(), result.p99Ms()));
        }
    }

    public Path file() {
        return file;
    }

    public void cancel() {
        running = false;
        samples.clear();
    }
}
