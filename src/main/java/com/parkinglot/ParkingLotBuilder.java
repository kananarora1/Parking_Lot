package com.parkinglot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;

public class ParkingLotBuilder {

    private final String name;
    private final Map<Integer, Map<SlotType, Integer>> levelConfigs = new LinkedHashMap<>();
    private final Set<String> gates = new LinkedHashSet<>();
    // slotId -> gateId -> distance
    private final Map<String, Map<String, Integer>> distances = new HashMap<>();
    private SlotAssignmentStrategy slotStrategy = new NearestSlotAssignmentStrategy();
    private PricingStrategy pricingStrategy = HourlyPricingStrategy.defaultRates();

    public ParkingLotBuilder(String name) { this.name = name; }

    public ParkingLotBuilder addLevel(int level, Map<SlotType, Integer> slotCounts) {
        levelConfigs.put(level, slotCounts);
        return this;
    }

    public ParkingLotBuilder addGate(String gateId) {
        gates.add(gateId);
        return this;
    }

    public ParkingLotBuilder addDistance(String slotId, String gateId, int distance) {
        distances.computeIfAbsent(slotId, k -> new HashMap<>()).put(gateId, distance);
        return this;
    }

    public ParkingLotBuilder slotStrategy(SlotAssignmentStrategy s) {
        this.slotStrategy = s;
        return this;
    }

    public ParkingLotBuilder pricingStrategy(PricingStrategy s) {
        this.pricingStrategy = s;
        return this;
    }

    public ParkingLot build() {
        if (gates.isEmpty())        throw new IllegalStateException("At least one gate required");
        if (levelConfigs.isEmpty()) throw new IllegalStateException("At least one level required");

        List<ParkingLevel> levels = new ArrayList<>();
        for (var entry : levelConfigs.entrySet()) {
            int levelNum = entry.getKey();
            List<ParkingSlot> slots = new ArrayList<>();
            entry.getValue().forEach((type, count) -> {
                for (int i = 1; i <= count; i++) {
                    String id = "L" + levelNum + "-" + type + "-" + i;
                    slots.add(new ParkingSlot(id, type, levelNum,
                            distances.getOrDefault(id, Map.of())));
                }
            });
            levels.add(new ParkingLevel(levelNum, slots));
        }

        return new ParkingLot(name, levels, gates, slotStrategy, pricingStrategy);
    }
}
