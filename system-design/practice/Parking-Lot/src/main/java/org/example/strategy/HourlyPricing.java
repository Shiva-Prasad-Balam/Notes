package org.example.strategy;

import org.example.entities.Ticket;
import org.example.enums.VehicleType;
import org.example.utils.Money;
import org.example.utils.ParkingTime;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

/**
 * Charges per hour based on vehicle type.
 * Minimum charge = 1 hour (even if parked for 5 minutes).
 */
public class HourlyPricing implements PricingStrategy {
    private final Map<VehicleType, Long> rates;

    public HourlyPricing() {
        rates = new EnumMap<>(VehicleType.class);
        rates.put(VehicleType.MOTORCYCLE, Money.rupees(10));
        rates.put(VehicleType.CAR, Money.rupees(20));
        rates.put(VehicleType.TRUCK, Money.rupees(30));
    }

    public HourlyPricing(long motorcycleRatePaise, long carRatePaise, long truckRatePaise) {
        rates = new EnumMap<>(VehicleType.class);
        rates.put(VehicleType.MOTORCYCLE, motorcycleRatePaise);
        rates.put(VehicleType.CAR, carRatePaise);
        rates.put(VehicleType.TRUCK, truckRatePaise);
    }

    @Override
    public long calculateFee(Ticket ticket, LocalDateTime exitTime) {
        long hours = ParkingTime.billableHours(ticket.getEntryTime(), exitTime);

        // An integer hour count times an integer rate is exact.
        long ratePaise = rates.getOrDefault(ticket.getVehicle().getType(), Money.rupees(20));
        return hours * ratePaise;
    }
}
