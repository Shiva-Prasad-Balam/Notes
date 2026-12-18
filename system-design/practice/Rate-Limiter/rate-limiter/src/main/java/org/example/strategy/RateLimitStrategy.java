package org.example.strategy;

public interface RateLimitStrategy {

    boolean allowRequest(String key);
    int getRemainingQuota(String key);

}

//import org.example.entities.Data;
//
//public interface RateLimitingStrategy {
//
//    boolean allowRequest(Data data);
//
//    void getUserStats(Data data);
//
//}
