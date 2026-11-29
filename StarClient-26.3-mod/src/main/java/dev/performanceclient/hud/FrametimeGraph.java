package dev.performanceclient.hud;

public final class FrametimeGraph {
    private long lastNanos;
    private double sum;
    private int count;
    private double worst;

    public void record(long nanos) {
        if (lastNanos != 0) {
            double delta = (nanos - lastNanos) / 1_000_000.0;
            sum += delta;
            count++;
            if (delta > worst) worst = delta;
        }
        lastNanos = nanos;
    }

    public float averageFps() {
        if (count == 0) return 0;
        double avgMs = sum / count;
        return (float) (1000.0 / avgMs);
    }

    public double last() {
        return worst;
    }

    public double worst() {
        return worst;
    }
}
