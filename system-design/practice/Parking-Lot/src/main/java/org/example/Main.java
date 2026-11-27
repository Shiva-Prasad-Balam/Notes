package org.example;


import org.example.entities.Floor;
import org.example.entities.ParkingLot;
import org.example.entities.Spot;
import org.example.entities.Ticket;
import org.example.enums.SpotType;
import org.example.enums.VehicleType;
import org.example.service.ParkingService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main (String[] args) {

        ParkingLot parkingLot = new ParkingLot();

        for(int f=0; f<5; f++){
            List<Spot> spotsInCurrFloor = new ArrayList<>();
            int spotTypeNum = 0;
            for(int s=1; s<=30; s++){
                SpotType spotType = SpotType.getSpotTypeById(spotTypeNum);
                Spot currSpot = new Spot(s, spotType);
                spotsInCurrFloor.add(currSpot);
                spotTypeNum++;
                spotTypeNum = spotTypeNum % 3;
            }
            Floor floor = new Floor(f, spotsInCurrFloor);
            parkingLot.addFloor(floor);
        }

        // vehicle num -> ticket
        Map<String, Ticket> tickets = new HashMap<>();

        ParkingService parkingService = new ParkingService();

        Ticket ticketParked = parkingService.park(parkingLot, VehicleType.CAR);

        tickets.put("AP29BU1111", ticketParked);

        Ticket ticketUnparked = parkingService.unpark(parkingLot, tickets.get("AP29BU1111"));

        tickets.remove("AP29BU1111");

    }
}