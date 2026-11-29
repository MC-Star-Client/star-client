package dev.performanceclient.hud;

/**
 * Keeps the most recent frame times (in milliseconds) for the HUD graph and
 * the FPS / frametime readout.
 */
public final class FrametimeGraph {
    public static final int CAPACITY = 120;

    private final float[] samples = new float[CAPACITY];
    private int index;
    private int filled;
    private double lastMs;

    public void record(double millis) {
        if (millis <= 0 || millis > 5000) return;
        samples[index] = (float) millis;
        index = (index + 1) % CAPACITY;
        if (filled < CAPACITY) filled++;
        lastMs = millis;
    }

    public void reset() {
        index = 0;
        filled = 0;
        lastMs = 0;
    }

    public int size() {
        return filled;
    }

    public int capacity() {
        return CAPACITY;
    }

    /** Sample 0 is the oldest entry, size()-1 the newest. */
    public float sample(int i) {
        int start = (index - filled + CAPACITY) % CAPACITY;
        return samples[(start + i) % CAPACITY];
    }

    public double lastMs() {
        return lastMs;
    }

    /** Worst frame time inside the current window. */
    public double worstMs() {
        double worst = 0;
        for (int i = 0; i < filled; i++) worst = Math.max(worst, sample(i));
        return worst;
    }

    public float averageFps() {
        if (filled == 0) return 0;
        double sum = 0;
        for (int i = 0; i < filled; i++) sum += sample(i);
        double avg = sum / filled;
        return avg <= 0 ? 0 : (float) (1000.0 / avg);
    }
}
