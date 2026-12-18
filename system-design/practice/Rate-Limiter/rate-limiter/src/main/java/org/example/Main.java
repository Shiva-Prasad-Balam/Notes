package org.example;

import org.example.config.RateLimiterConfig;
import org.example.controller.RateLimiter;
import org.example.enums.RateLimitAlgorithm;
import org.example.factory.RateLimiterFactory;
import org.example.strategy.FixedWindowCounterStrategy;
import org.example.strategy.SlidingWindowLogStrategy;

public class Main {
    public static void main (String[] args) {
        System.out.println("Demonstrating Rate Limiter System");

        RateLimiterConfig cfg = new RateLimiterConfig(5, 10_000L, 5_000L);

        RateLimiter rateLimitingSystem = RateLimiterFactory.create(RateLimitAlgorithm.TOKEN_BUCKET, cfg);

        for (int i = 1; i <= 7; i++) {
            System.out.println("TB #" + i + " -> " + rateLimitingSystem.allowRequest("u1") + " (rem=" + rateLimitingSystem.getRemainingQuota("u1") + ")");
        }

        rateLimitingSystem.setStrategy(new SlidingWindowLogStrategy(3, 10_000L));
        for (int i = 1; i <= 4; i++) {
            System.out.println("SWL #" + i + " -> " + rateLimitingSystem.allowRequest("u2"));
        }

        rateLimitingSystem.setStrategy(new FixedWindowCounterStrategy(2, 5_000L));
        for (int i = 1; i <= 3; i++) {
            System.out.println("FWC #" + i + " -> " + rateLimitingSystem.allowRequest("u3"));
        }


        for(int i=0; i<15; i++) {
            boolean allowed = rateLimitingSystem.allowRequest("client1");
            System.out.println("Request for client1 " + (i+1) + " allowed: " + allowed);
            boolean isAllowed = rateLimitingSystem.allowRequest("client2");
            System.out.println("Request for client2 " + (i+1) + " allowed: " + isAllowed);
        }

        System.out.println("Demonstrating thread safety by changing strategy and parameters concurrently");
        Thread thread2 = new Thread(() -> {
            for(int i=0; i<25; i++) {
                boolean allowed = rateLimitingSystem.allowRequest("client1");
                System.out.println("Request for client1 " + (i+1) + " allowed: " + allowed);
            }
        });

        RateLimiter slidingWindowRateLimiter = RateLimiterFactory.create(RateLimitAlgorithm.SLIDING_WINDOW_LOG, cfg);
        Thread thread1 = new Thread(() -> {
            for(int i=0; i<25; i++) {
                boolean allowed = slidingWindowRateLimiter.allowRequest("client3");
                System.out.println("Request for client3 " + (i+1) + " allowed: " + allowed);
            }
        });

        thread1.start();
        thread2.start();
    }
}