package dev.performanceclient.pvp;

import java.util.*;

public final class ClickCounter {
    private final List<Long> clicks = new ArrayList<>();

    public void click(long now) {
        clicks.add(now);
        // Prune old clicks (1 second)
        while (!clicks.isEmpty() && clicks.get(0) < now - 1_000_000_000L) {
            clicks.remove(0);
        }
    }

    public int cps(long now) {
        int count = 0;
        for (long t : clicks) {
            if (t > now - 1_000_000_000L) count++;
        }
        return count;
    }
}
