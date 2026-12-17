package org.example;

import org.example.controller.RateLimitingSystem;
import org.example.strategy.SlidingWindowLog;

public class Main {
    public static void main (String[] args) {
        System.out.println("Demonstrating Rate Limiter System");

        RateLimitingSystem rateLimitingSystem = new RateLimitingSystem();

        for(int i=0; i<15; i++) {
            boolean allowed = rateLimitingSystem.allowRequest("client1");
            System.out.println("Request for client1 " + (i+1) + " allowed: " + allowed);
            boolean isAllowed = rateLimitingSystem.allowRequest("client2");
            System.out.println("Request for client2 " + (i+1) + " allowed: " + isAllowed);
        }

        System.out.println("Demonstrating thread safety by changing strategy and parameters concurrently");
        Thread thread2 = new Thread(() -> {
            rateLimitingSystem.changeTokenBucketCapacity(20);
            rateLimitingSystem.changeTokenBucketRefillRate(5);
            for(int i=0; i<25; i++) {
                boolean allowed = rateLimitingSystem.allowRequest("client1");
                System.out.println("Request for client1 " + (i+1) + " allowed: " + allowed);
            }
        });

        Thread thread1 = new Thread(() -> {
            rateLimitingSystem.changeStrategy(new SlidingWindowLog(10000, 5));
            for(int i=0; i<25; i++) {
                boolean allowed = rateLimitingSystem.allowRequest("client3");
                System.out.println("Request for client3 " + (i+1) + " allowed: " + allowed);
            }
        });

        thread1.start();
        thread2.start();
    }
}