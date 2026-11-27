package org.example.entities;

import java.util.ArrayList;
import java.util.List;

public class ParkingLot {
    List<Floor> floors;

    public ParkingLot() {
        floors = new ArrayList<>();
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public void addFloor(Floor floor) {
        floors.add(floor);
    }
}
