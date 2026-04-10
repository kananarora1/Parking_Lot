package com.parkinglot;

public final class Vehicle {

    private final String licensePlate;
    private final VehicleType type;

    public Vehicle(String licensePlate, VehicleType type) {
        if (licensePlate == null || licensePlate.isBlank())
            throw new IllegalArgumentException("License plate required");
        this.licensePlate = licensePlate.trim();
        this.type = type;
    }

    public String getLicensePlate() { return licensePlate; }
    public VehicleType getType()    { return type; }

    @Override
    public String toString() { return type + "[" + licensePlate + "]"; }
}
