package com.parkinglot;

import java.util.Map;

public final class ParkingSlot {

    private final String slotId;
    private final SlotType type;
    private final int level;
    private final Map<String, Integer> distanceFromGate; // gateId -> distance

    private boolean occupied;
    private Vehicle parkedVehicle;

    public ParkingSlot(String slotId, SlotType type, int level, Map<String, Integer> distanceFromGate) {
        this.slotId           = slotId;
        this.type             = type;
        this.level            = level;
        this.distanceFromGate = distanceFromGate;
    }

    public boolean isAvailable() { return !occupied; }

    public synchronized void occupy(Vehicle vehicle) {
        if (occupied) throw new IllegalStateException(slotId + " is already occupied");
        this.parkedVehicle = vehicle;
        this.occupied = true;
    }

    public synchronized Vehicle vacate() {
        if (!occupied) throw new IllegalStateException(slotId + " is not occupied");
        Vehicle v = parkedVehicle;
        parkedVehicle = null;
        occupied = false;
        return v;
    }

    public int distanceTo(String gateId) {
        Integer d = distanceFromGate.get(gateId);
        if (d == null) throw new IllegalArgumentException("No distance configured for gate: " + gateId);
        return d;
    }

    public String getSlotId() { return slotId; }
    public SlotType getType() { return type; }
    public int getLevel()     { return level; }

    @Override
    public String toString() {
        return slotId + "(" + type + ", L" + level + ", " + (occupied ? "OCCUPIED" : "FREE") + ")";
    }
}
