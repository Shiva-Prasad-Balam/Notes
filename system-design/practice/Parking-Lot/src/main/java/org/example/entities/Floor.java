package org.example.entities;

import java.util.List;

public class Floor {
    Integer id;
    List<Spot> spots;

    public Floor(Integer floorNumber, List<Spot> spots) {
        this.id = floorNumber;
        this.spots = spots;
    }

    public Integer getFloorNumber() {
        return this.id;
    }

    public List<Spot> getSpots() {
        return this.spots;
    }
}
