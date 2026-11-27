package org.example.entities;

import org.example.enums.SpotType;

public class Spot {
    Integer id;
    SpotType spotType;
    Boolean available = true;

    public Spot (Integer id, SpotType spotType) {
        this.id = id;
        this.spotType = spotType;
    }

    public Integer getId() {
        return this.id;
    }

    public SpotType getSpotType() {
        return this.spotType;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public boolean isAvailable() {
        return this.available;
    }
}