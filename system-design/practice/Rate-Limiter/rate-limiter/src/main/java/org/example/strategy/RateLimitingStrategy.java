package org.example.strategy;

import org.example.entities.Data;

public interface RateLimitingStrategy {

    boolean allowRequest(Data data);

    void getUserStats(Data data);

}
