package org.example.strategy;

import org.example.entities.Data;

import java.util.Queue;

public class SlidingWindowLog implements RateLimitingStrategy {
    private long windowSizeInMillis;
    private long maxRequestsInWindow;

    public SlidingWindowLog(long windowSizeInMillis, long maxRequestsInWindow) {
        this.windowSizeInMillis = windowSizeInMillis;
        this.maxRequestsInWindow = maxRequestsInWindow;
    }

    @Override
    public boolean allowRequest(Data data) {
        // Implement sliding window log logic here
        long now = System.currentTimeMillis();
        Queue<Long> requestTimestamps = data.getRequestTimestamps();

        requestTimestamps.add(now);

        while(!requestTimestamps.isEmpty() && (now - requestTimestamps.peek() > windowSizeInMillis)) {
            requestTimestamps.poll();
        }

        if (requestTimestamps.size() <= maxRequestsInWindow) {
            return true;
        }

        return false;
    }

    @Override
    public void getUserStats(Data data) {
        // Implement sliding window log stats logic here
        Long now = System.currentTimeMillis();
        Queue<Long> requestTimestamps = data.getRequestTimestamps();
        while(!requestTimestamps.isEmpty() && (now - requestTimestamps.peek() > windowSizeInMillis)) {
            requestTimestamps.poll();
        }
        System.out.println("User Stats - Sliding Window Log:");
        System.out.println("Requests in Window: " + requestTimestamps.size());
    }

    public long getWindowSizeInMillis() {
        return windowSizeInMillis;
    }

    public void setWindowSizeInMillis(long windowSizeInMillis) {
        this.windowSizeInMillis = windowSizeInMillis;
    }

    public long getMaxRequestsInWindow() {
        return maxRequestsInWindow;
    }

    public void setMaxRequestsInWindow(long maxRequestsInWindow) {
        this.maxRequestsInWindow = maxRequestsInWindow;
    }
}
