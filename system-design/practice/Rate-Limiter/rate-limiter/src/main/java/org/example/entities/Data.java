package org.example.entities;

import java.util.LinkedList;
import java.util.Queue;

public class Data {

    private Long availableTokens;
    private Long lastRequestTimestamp;

    private final Queue<Long> requestTimestamps; // For Sliding Window Log strategy


    public Data(Long availableTokens, Long lastRequestTimestamp) {
        this.availableTokens = availableTokens;
        this.lastRequestTimestamp = lastRequestTimestamp;
        this.requestTimestamps = new LinkedList<>();
    }

    public Long getAvailableTokens() {
        return availableTokens;
    }

    public void setAvailableTokens(Long availableTokens) {
        this.availableTokens = availableTokens;
    }

    public Long getLastRequestTimestamp() {
        return lastRequestTimestamp;
    }

    public void setLastRequestTimestamp(Long lastRequestTimestamp) {
        this.lastRequestTimestamp = lastRequestTimestamp;
    }

    public Queue<Long> getRequestTimestamps() {
        return requestTimestamps;
    }
}
