package org.example.controller;

import org.example.strategy.RateLimitStrategy;

import java.util.concurrent.locks.ReentrantLock;

public final class RateLimiter {
    private RateLimitStrategy strategy;
    private final ReentrantLock lock = new ReentrantLock();

    public RateLimiter(RateLimitStrategy strategy) {
        this.strategy = strategy;
    }

    public boolean allowRequest(String key) {
        lock.lock();
        try {
            return strategy.allowRequest(key);
        } finally {
            lock.unlock();
        }
    }

    public int getRemainingQuota(String key) {
        lock.lock();
        try {
            return strategy.getRemainingQuota(key);
        } finally {
            lock.unlock();
        }
    }

    public void setStrategy(RateLimitStrategy strategy) {
        lock.lock();
        try {
            this.strategy = strategy;
        } finally {
            lock.unlock();
        }
    }
}

//import org.example.entities.Data;
//import org.example.strategy.RateLimitingStrategy;
//import org.example.strategy.SlidingWindowLog;
//import org.example.strategy.TokenBucket;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.concurrent.locks.ReentrantLock;
//
//public class RateLimitingSystem {
//    private final Map<String, Data> clientDataMap;
//    private RateLimitingStrategy rateLimitingStrategy;
//    private final ReentrantLock lock = new ReentrantLock();
//
//    public RateLimitingSystem() {
//        this.clientDataMap = new HashMap<String, Data>();
//        this.rateLimitingStrategy = new TokenBucket(10, 2); // Default strategy with capacity 10 and refill rate 2 tokens/sec
//    }
//
//    public boolean allowRequest(String clientId) {
//        try {
//            lock.lock();
//            Data data = clientDataMap.get(clientId);
//            if (data == null) {
//                data = new Data(0L, System.currentTimeMillis());
//                clientDataMap.put(clientId, data);
//            }
//            return rateLimitingStrategy.allowRequest(data);
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    public void getUserStats(String clientId) {
//        System.out.println("User stats for clientId: " + clientId);
//        rateLimitingStrategy.getUserStats(clientDataMap.get(clientId));
//    }
//
//    public void changeStrategy(RateLimitingStrategy newStrategy) {
//        this.rateLimitingStrategy = newStrategy;
//    }
//
//    public void changeTokenBucketCapacity(long capacity) {
//        if (rateLimitingStrategy instanceof TokenBucket) {
//            ((TokenBucket) rateLimitingStrategy).setCapacity(capacity);
//        }
//    }
//
//    public void changeTokenBucketRefillRate(long refillRate) {
//        if (rateLimitingStrategy instanceof TokenBucket) {
//            ((TokenBucket) rateLimitingStrategy).setRefillRate(refillRate);
//        }
//    }
//
//    public void changeSlidingWindowLogParameters(long windowSizeInMillis, long maxRequestsInWindow) {
//        if (rateLimitingStrategy instanceof SlidingWindowLog) {
//            ((SlidingWindowLog) rateLimitingStrategy).setWindowSizeInMillis(windowSizeInMillis);
//            ((SlidingWindowLog) rateLimitingStrategy).setMaxRequestsInWindow(maxRequestsInWindow);
//        }
//    }
//
//}
