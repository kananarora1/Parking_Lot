package com.parkinglot;

import java.util.Map;

// Standard 2-level lot used across tests
// Layout per level: 3 SMALL, 2 MEDIUM, 1 LARGE
// Gates: GATE_A (left side), GATE_B (right side)
public final class TestParkingLotBuilder {

    private TestParkingLotBuilder() {}

    public static ParkingLot build() {
        Map<SlotType, Integer> perLevel = Map.of(SlotType.SMALL, 3, SlotType.MEDIUM, 2, SlotType.LARGE, 1);

        return new ParkingLotBuilder("TestLot")
                .addLevel(1, perLevel)
                .addLevel(2, perLevel)
                .addGate("GATE_A")
                .addGate("GATE_B")
                // Level 1
                .addDistance("L1-SMALL-1",  "GATE_A", 10).addDistance("L1-SMALL-1",  "GATE_B", 50)
                .addDistance("L1-SMALL-2",  "GATE_A", 20).addDistance("L1-SMALL-2",  "GATE_B", 40)
                .addDistance("L1-SMALL-3",  "GATE_A", 30).addDistance("L1-SMALL-3",  "GATE_B", 30)
                .addDistance("L1-MEDIUM-1", "GATE_A", 15).addDistance("L1-MEDIUM-1", "GATE_B", 35)
                .addDistance("L1-MEDIUM-2", "GATE_A", 25).addDistance("L1-MEDIUM-2", "GATE_B", 25)
                .addDistance("L1-LARGE-1",  "GATE_A", 40).addDistance("L1-LARGE-1",  "GATE_B", 10)
                // Level 2 (farther from both gates)
                .addDistance("L2-SMALL-1",  "GATE_A", 110).addDistance("L2-SMALL-1",  "GATE_B", 150)
                .addDistance("L2-SMALL-2",  "GATE_A", 120).addDistance("L2-SMALL-2",  "GATE_B", 140)
                .addDistance("L2-SMALL-3",  "GATE_A", 130).addDistance("L2-SMALL-3",  "GATE_B", 130)
                .addDistance("L2-MEDIUM-1", "GATE_A", 115).addDistance("L2-MEDIUM-1", "GATE_B", 135)
                .addDistance("L2-MEDIUM-2", "GATE_A", 125).addDistance("L2-MEDIUM-2", "GATE_B", 125)
                .addDistance("L2-LARGE-1",  "GATE_A", 140).addDistance("L2-LARGE-1",  "GATE_B", 110)
                .build();
    }
}
