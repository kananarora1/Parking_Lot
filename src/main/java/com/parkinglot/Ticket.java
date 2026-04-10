package com.parkinglot;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

// Issued at park time — acts as both parking token and entry invoice
public final class Ticket {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final SlotType requestedType; // used for billing, not necessarily the assigned slot type
    private final String entryGateId;
    private final LocalDateTime entryTime;

    public Ticket(Vehicle vehicle, ParkingSlot slot, SlotType requestedType,
                  String entryGateId, LocalDateTime entryTime) {
        this.ticketId    = UUID.randomUUID().toString();
        this.vehicle     = vehicle;
        this.slot        = slot;
        this.requestedType = requestedType;
        this.entryGateId = entryGateId;
        this.entryTime   = entryTime;
    }

    public String getTicketId()        { return ticketId; }
    public Vehicle getVehicle()        { return vehicle; }
    public ParkingSlot getSlot()       { return slot; }
    public SlotType getRequestedType() { return requestedType; }
    public String getEntryGateId()     { return entryGateId; }
    public LocalDateTime getEntryTime(){ return entryTime; }

    @Override
    public String toString() {
        return "=== TICKET ===" + "\n"
                + "ID       : " + ticketId + "\n"
                + "Vehicle  : " + vehicle + "\n"
                + "Gate     : " + entryGateId + "\n"
                + "Entry    : " + entryTime.format(FMT) + "\n"
                + "Slot     : " + slot.getSlotId() + " (" + slot.getType() + ", Level " + slot.getLevel() + ")\n"
                + "Billed As: " + requestedType + "\n"
                + "==============";
    }
}
