package com.parkinglot.strategy;

import com.parkinglot.NearestSlotAssignmentStrategy;
import com.parkinglot.ParkingSlot;
import com.parkinglot.SlotType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class NearestSlotAssignmentStrategyTest {

    private NearestSlotAssignmentStrategy strategy;

    @BeforeEach
    void setUp() { strategy = new NearestSlotAssignmentStrategy(); }

    @Test
    void returnsEmptyForEmptyList() {
        assertTrue(strategy.findBestSlot(List.of(), "GATE_A").isEmpty());
    }

    @Test
    void returnsNearestSlot() {
        ParkingSlot far  = slot("S1", 100);
        ParkingSlot near = slot("S2", 10);
        ParkingSlot mid  = slot("S3", 50);

        Optional<ParkingSlot> result = strategy.findBestSlot(List.of(far, near, mid), "GATE_A");
        assertEquals("S2", result.get().getSlotId());
    }

    @Test
    void breaksTiesBySlotId() {
        ParkingSlot a = slot("S-A", 20);
        ParkingSlot b = slot("S-B", 20);

        assertEquals("S-A", strategy.findBestSlot(List.of(b, a), "GATE_A").get().getSlotId());
    }

    @Test
    void throwsWhenGateNotConfiguredOnMultipleSlots() {
        ParkingSlot s1 = slot("S1", 10);
        ParkingSlot s2 = slot("S2", 20);
        // GATE_B not in distance map → comparator throws
        assertThrows(IllegalArgumentException.class,
                () -> strategy.findBestSlot(List.of(s1, s2), "GATE_B"));
    }

    private ParkingSlot slot(String id, int distance) {
        return new ParkingSlot(id, SlotType.SMALL, 1, Map.of("GATE_A", distance));
    }
}
