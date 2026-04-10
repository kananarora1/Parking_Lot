package com.parkinglot;

import java.util.List;
import java.util.stream.Collectors;

public final class ParkingLevel {

    private final int levelNumber;
    private final List<ParkingSlot> slots;

    public ParkingLevel(int levelNumber, List<ParkingSlot> slots) {
        this.levelNumber = levelNumber;
        this.slots = slots;
    }

    public List<ParkingSlot> availableSlots(SlotType type) {
        return slots.stream()
                .filter(s -> s.getType() == type && s.isAvailable())
                .collect(Collectors.toList());
    }

    public List<ParkingSlot> getAllSlots() { return slots; }
    public int getLevelNumber()            { return levelNumber; }
}
