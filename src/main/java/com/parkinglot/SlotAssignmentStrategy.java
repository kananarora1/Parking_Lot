package com.parkinglot;

import java.util.List;
import java.util.Optional;

public interface SlotAssignmentStrategy {
    Optional<ParkingSlot> findBestSlot(List<ParkingSlot> available, String entryGateId);
}
