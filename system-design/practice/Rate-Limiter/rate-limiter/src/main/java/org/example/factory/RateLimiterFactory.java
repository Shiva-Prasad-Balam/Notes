package org.example.factory;

import org.example.config.RateLimiterConfig;
import org.example.controller.RateLimiter;
import org.example.enums.RateLimitAlgorithm;
import org.example.strategy.FixedWindowCounterStrategy;
import org.example.strategy.RateLimitStrategy;
import org.example.strategy.SlidingWindowLogStrategy;
import org.example.strategy.TokenBucketStrategy;

public class RateLimiterFactory {
    private RateLimiterFactory() {}

    public static RateLimiter create(RateLimitAlgorithm algorithm, RateLimiterConfig config) {
        RateLimitStrategy strategy = switch (algorithm) {
            case TOKEN_BUCKET -> new TokenBucketStrategy(config.getMaxRequests(), config.getRefillIntervalMs());
            case SLIDING_WINDOW_LOG -> new SlidingWindowLogStrategy(config.getMaxRequests(), config.getWindowSizeMs());
            case FIXED_WINDOW_COUNTER -> new FixedWindowCounterStrategy(config.getMaxRequests(), config.getWindowSizeMs());
        };
        return new RateLimiter(strategy);
    }
}
