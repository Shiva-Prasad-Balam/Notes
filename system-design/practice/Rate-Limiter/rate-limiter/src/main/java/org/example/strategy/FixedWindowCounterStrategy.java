package org.example.strategy;

import java.util.concurrent.ConcurrentHashMap;

public final class FixedWindowCounterStrategy implements RateLimitStrategy {
    private static final class WindowCounter {
        long windowStartMs;
        int count;
        WindowCounter(long start, int count) {
            this.windowStartMs = start;
            this.count = count;
        }
    }

    private final int maxRequests;
    private final long windowSizeMs;
    private final ConcurrentHashMap<String, WindowCounter> clientCounters = new ConcurrentHashMap<>();

    public FixedWindowCounterStrategy(int maxRequests, long windowSizeMs) {
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
    }

    @Override
    public boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        long windowStart = (now / windowSizeMs) * windowSizeMs;
        final boolean[] allowed = {false};
        clientCounters.compute(key, (k, wc) -> {
            if (wc == null || wc.windowStartMs != windowStart) {
                allowed[0] = true;
                return new WindowCounter(windowStart, 1);
            }
            if (wc.count < maxRequests) {
                wc.count++;
                allowed[0] = true;
            }
            return wc;
        });
        return allowed[0];
    }

    @Override
    public int getRemainingQuota(String key) {
        long now = System.currentTimeMillis();
        long windowStart = (now / windowSizeMs) * windowSizeMs;
        WindowCounter wc = clientCounters.get(key);
        if (wc == null || wc.windowStartMs != windowStart) return maxRequests;
        return Math.max(0, maxRequests - wc.count);
    }
}
