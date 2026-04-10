package com.parkinglot.exception;

import com.parkinglot.SlotType;
import com.parkinglot.VehicleType;

public class NoSlotAvailableException extends RuntimeException {
    public NoSlotAvailableException(VehicleType vehicleType, SlotType requestedType) {
        super("No slot available for " + vehicleType + " requesting " + requestedType + " or larger");
    }
}
