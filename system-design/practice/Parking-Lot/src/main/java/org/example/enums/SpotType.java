package org.example.enums;

import java.util.Arrays;
import java.util.List;

public enum SpotType {
    SMALL(0, List.of(VehicleType.MOTORCYCLE)),
    MEDIUM(1, List.of(VehicleType.MOTORCYCLE, VehicleType.CAR)),
    LARGE(2, List.of(VehicleType.MOTORCYCLE, VehicleType.CAR, VehicleType.TRUCK));

    private int spotTypeId;
    private List<VehicleType> allowedVehicleTypes;

    SpotType (int spotTypeId, List<VehicleType> allowedVehicleTypes) {
    }

    public static SpotType getSpotTypeById (int spotTypeId) {
        return Arrays.stream(SpotType.values()).filter(x -> x.spotTypeId == spotTypeId).findFirst().orElse(null);
    }
}
