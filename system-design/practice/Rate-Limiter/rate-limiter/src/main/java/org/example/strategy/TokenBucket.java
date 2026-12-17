package org.example.strategy;

import org.example.entities.Data;

public class TokenBucket implements RateLimitingStrategy {
    private long capacity;
    private long refillRate;

    public TokenBucket (long capacity, long refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
    }

    @Override
    public boolean allowRequest(Data data) {
        // Implement token bucket logic here
        long currTokensUsed = data.getAvailableTokens();
        long lastRequestTimestamp = data.getLastRequestTimestamp();

        long now = System.currentTimeMillis();
        long timeElapsed = now - lastRequestTimestamp;
        long tokensToAdd = (timeElapsed / 1000) * refillRate;

        long newTokens = Math.min(currTokensUsed + tokensToAdd, capacity);
        data.setAvailableTokens(newTokens);

        if (newTokens >= 1) {
            data.setAvailableTokens(newTokens - 1);
            data.setLastRequestTimestamp(now);
            return true;
        }

        return false;
    }

    @Override
    public void getUserStats(Data data) {
        // Implement token bucket stats logic
        long currTokensUsed = data.getAvailableTokens();
        long lastRequestTimestamp = data.getLastRequestTimestamp();

        long newTokens = Math.min(currTokensUsed + ((System.currentTimeMillis() - lastRequestTimestamp) / 1000) * refillRate, capacity);

        System.out.println("Available tokens: " + data.getAvailableTokens());
        System.out.println("Last request timestamp: " + data.getLastRequestTimestamp());
        System.out.println("Current tokens: " + newTokens);
    }

    public long getCapacity() {
        return capacity;
    }

    public void setCapacity(long capacity) {
        this.capacity = capacity;
    }

    public long getRefillRate() {
        return refillRate;
    }

    public void setRefillRate(long refillRate) {
        this.refillRate = refillRate;
    }
}
