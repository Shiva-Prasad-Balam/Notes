package org.example.service;

import org.example.entities.ParkingLot;
import org.example.entities.Ticket;
import org.example.enums.VehicleType;

public class ParkingService {

    public ParkingService() {

    }

    public Ticket park(ParkingLot parkingLot, VehicleType vehicleType) {
        // getFirst available spot based on vehicleType
        // setFloor spot pricingType, entryTime
        return Ticket;
    }

    public Ticket unpark(ParkingLot parkingLot, Ticket ticket) {
        // calculate price and set in ticket
        // make the spot available
        return Ticket;
    }

}
