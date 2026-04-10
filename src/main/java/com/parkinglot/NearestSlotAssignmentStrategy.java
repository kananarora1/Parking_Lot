package com.parkinglot;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Picks the slot closest to the entry gate; ties broken by slotId
public class NearestSlotAssignmentStrategy implements SlotAssignmentStrategy {

    @Override
    public Optional<ParkingSlot> findBestSlot(List<ParkingSlot> available, String entryGateId) {
        return available.stream()
                .min(Comparator.comparingInt((ParkingSlot s) -> s.distanceTo(entryGateId))
                        .thenComparing(ParkingSlot::getSlotId));
    }
}
