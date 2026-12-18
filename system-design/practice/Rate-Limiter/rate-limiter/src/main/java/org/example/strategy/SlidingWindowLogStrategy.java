package org.example.strategy;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

public final class SlidingWindowLogStrategy implements RateLimitStrategy {
    private final int maxRequests;
    private final long windowSizeMs;
    private final ConcurrentHashMap<String, Deque<Long>> clientLogs = new ConcurrentHashMap<>();

    public SlidingWindowLogStrategy(int maxRequests, long windowSizeMs) {
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
    }

    @Override
    public boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        final boolean[] allowed = {false};
        clientLogs.compute(key, (k, log) -> {
            Deque<Long> q = (log == null) ? new ArrayDeque<>() : log;
            evict(q, now);
            if (q.size() < maxRequests) {
                q.addLast(now);
                allowed[0] = true;
            }
            return q.isEmpty() && !allowed[0] ? null : q;
        });
        return allowed[0];
    }

    private void evict(Deque<Long> q, long now) {
        long cutoff = now - windowSizeMs;
        while (!q.isEmpty() && q.peekFirst() <= cutoff) {
            q.pollFirst();
        }
    }

    @Override
    public int getRemainingQuota(String key) {
        long now = System.currentTimeMillis();
        Deque<Long> q = clientLogs.get(key);
        if (q == null) return maxRequests;
        synchronized (q) {
            evict(q, now);
            return Math.max(0, maxRequests - q.size());
        }
    }

}

//import org.example.entities.Data;
//
//import java.util.Queue;
//
//public class SlidingWindowLog implements RateLimitingStrategy {
//    private long windowSizeInMillis;
//    private long maxRequestsInWindow;
//
//    public SlidingWindowLog(long windowSizeInMillis, long maxRequestsInWindow) {
//        this.windowSizeInMillis = windowSizeInMillis;
//        this.maxRequestsInWindow = maxRequestsInWindow;
//    }
//
//    @Override
//    public boolean allowRequest(Data data) {
//        // Implement sliding window log logic here
//        long now = System.currentTimeMillis();
//        Queue<Long> requestTimestamps = data.getRequestTimestamps();
//
//        requestTimestamps.add(now);
//
//        while(!requestTimestamps.isEmpty() && (now - requestTimestamps.peek() > windowSizeInMillis)) {
//            requestTimestamps.poll();
//        }
//
//        if (requestTimestamps.size() <= maxRequestsInWindow) {
//            return true;
//        }
//
//        return false;
//    }
//
//    @Override
//    public void getUserStats(Data data) {
//        // Implement sliding window log stats logic here
//        Long now = System.currentTimeMillis();
//        Queue<Long> requestTimestamps = data.getRequestTimestamps();
//        while(!requestTimestamps.isEmpty() && (now - requestTimestamps.peek() > windowSizeInMillis)) {
//            requestTimestamps.poll();
//        }
//        System.out.println("User Stats - Sliding Window Log:");
//        System.out.println("Requests in Window: " + requestTimestamps.size());
//    }
//
//    public long getWindowSizeInMillis() {
//        return windowSizeInMillis;
//    }
//
//    public void setWindowSizeInMillis(long windowSizeInMillis) {
//        this.windowSizeInMillis = windowSizeInMillis;
//    }
//
//    public long getMaxRequestsInWindow() {
//        return maxRequestsInWindow;
//    }
//
//    public void setMaxRequestsInWindow(long maxRequestsInWindow) {
//        this.maxRequestsInWindow = maxRequestsInWindow;
//    }
//}
