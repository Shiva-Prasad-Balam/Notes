package org.example.strategy;

import org.example.entities.Ticket;
import org.example.enums.VehicleType;
import org.example.utils.Money;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

/**
 * Flat fee regardless of duration.
 * Good for mall parking, airport short-term, etc.
 */
public class FlatRatePricing implements PricingStrategy {
    private final Map<VehicleType, Long> flatRates;

    public FlatRatePricing() {
        flatRates = new EnumMap<>(VehicleType.class);
        flatRates.put(VehicleType.MOTORCYCLE, Money.rupees(20));
        flatRates.put(VehicleType.CAR, Money.rupees(50));
        flatRates.put(VehicleType.TRUCK, Money.rupees(100));
    }

    public FlatRatePricing(long motorcycleRatePaise, long carRatePaise, long truckRatePaise) {
        flatRates = new EnumMap<>(VehicleType.class);
        flatRates.put(VehicleType.MOTORCYCLE, motorcycleRatePaise);
        flatRates.put(VehicleType.CAR, carRatePaise);
        flatRates.put(VehicleType.TRUCK, truckRatePaise);
    }

    @Override
    public long calculateFee(Ticket ticket, LocalDateTime exitTime) {
        return flatRates.getOrDefault(ticket.getVehicle().getType(), Money.rupees(50));
    }
}
