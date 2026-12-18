package org.example.config;

public class RateLimiterConfig {
    private final int maxRequests;
    private final long windowSizeMs;
    private final long refillIntervalMs;

    public RateLimiterConfig(int maxRequests, long windowSizeMs, long refillIntervalMs) {
        if (maxRequests <= 0 || windowSizeMs <= 0 || refillIntervalMs <= 0) {
            throw new IllegalArgumentException("Limits and intervals must be positive");
        }
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
        this.refillIntervalMs = refillIntervalMs;
    }

    public int getMaxRequests() { return maxRequests; }
    public long getWindowSizeMs() { return windowSizeMs; }
    public long getRefillIntervalMs() { return refillIntervalMs; }
}
