package com.parkinglot;

public interface PricingStrategy {
    double calculateAmount(SlotType slotType, long durationMinutes);
}
