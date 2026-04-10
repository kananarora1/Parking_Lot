package com.parkinglot;

public enum VehicleType {
    BIKE(1), CAR(2), BUS(3);

    final int size;
    VehicleType(int size) { this.size = size; }
}
