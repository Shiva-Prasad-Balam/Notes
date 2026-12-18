package org.example.strategy;

import java.util.concurrent.ConcurrentHashMap;

public final class TokenBucketStrategy implements RateLimitStrategy {
    private static final class Bucket {
        double tokens;
        long lastRefillMs;
        Bucket(double tokens, long lastRefillMs) {
            this.tokens = tokens;
            this.lastRefillMs = lastRefillMs;
        }
    }

    private final int maxTokens;
    private final long refillIntervalMs;
    private final ConcurrentHashMap<String, Bucket> clientBuckets = new ConcurrentHashMap<>();

    public TokenBucketStrategy(int maxTokens, long refillIntervalMs) {
        this.maxTokens = maxTokens;
        this.refillIntervalMs = refillIntervalMs;
    }

    @Override
    public boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        final boolean[] allowed = {false};
        clientBuckets.compute(key, (k, b) -> {
            if (b == null) {
                allowed[0] = true;
                return new Bucket(maxTokens - 1.0, now);
            }
            refill(b, now);
            if (b.tokens >= 1.0) {
                b.tokens -= 1.0;
                allowed[0] = true;
            }
            return b;
        });
        return allowed[0];
    }

    private void refill(Bucket b, long now) {
        long elapsed = Math.max(0L, now - b.lastRefillMs);
        if (elapsed > 0) {
            double added = (elapsed / (double) refillIntervalMs) * maxTokens;
            b.tokens = Math.min(maxTokens, b.tokens + added);
            b.lastRefillMs = now;
        }
    }

    @Override
    public int getRemainingQuota(String key) {
        long now = System.currentTimeMillis();
        Bucket b = clientBuckets.get(key);
        if (b == null) return maxTokens;
        final int[] rem = {0};
        clientBuckets.computeIfPresent(key, (k, cur) -> {
            refill(cur, now);
            rem[0] = (int) Math.floor(cur.tokens);
            return cur;
        });
        return rem[0];
    }

}

//import org.example.entities.Data;
//
//public class TokenBucket implements RateLimitingStrategy {
//    private long capacity;
//    private long refillRate;
//
//    public TokenBucket (long capacity, long refillRate) {
//        this.capacity = capacity;
//        this.refillRate = refillRate;
//    }
//
//    @Override
//    public boolean allowRequest(Data data) {
//        // Implement token bucket logic here
//        long currTokensUsed = data.getAvailableTokens();
//        long lastRequestTimestamp = data.getLastRequestTimestamp();
//
//        long now = System.currentTimeMillis();
//        long timeElapsed = now - lastRequestTimestamp;
//        long tokensToAdd = (timeElapsed / 1000) * refillRate;
//
//        long newTokens = Math.min(currTokensUsed + tokensToAdd, capacity);
//        data.setAvailableTokens(newTokens);
//
//        if (newTokens >= 1) {
//            data.setAvailableTokens(newTokens - 1);
//            data.setLastRequestTimestamp(now);
//            return true;
//        }
//
//        return false;
//    }
//
//    @Override
//    public void getUserStats(Data data) {
//        // Implement token bucket stats logic
//        long currTokensUsed = data.getAvailableTokens();
//        long lastRequestTimestamp = data.getLastRequestTimestamp();
//
//        long newTokens = Math.min(currTokensUsed + ((System.currentTimeMillis() - lastRequestTimestamp) / 1000) * refillRate, capacity);
//
//        System.out.println("Available tokens: " + data.getAvailableTokens());
//        System.out.println("Last request timestamp: " + data.getLastRequestTimestamp());
//        System.out.println("Current tokens: " + newTokens);
//    }
//
//    public long getCapacity() {
//        return capacity;
//    }
//
//    public void setCapacity(long capacity) {
//        this.capacity = capacity;
//    }
//
//    public long getRefillRate() {
//        return refillRate;
//    }
//
//    public void setRefillRate(long refillRate) {
//        this.refillRate = refillRate;
//    }
//}
