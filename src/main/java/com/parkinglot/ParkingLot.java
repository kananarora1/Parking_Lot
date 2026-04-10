package com.parkinglot;

import com.parkinglot.exception.InvalidTicketException;
import com.parkinglot.exception.NoSlotAvailableException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * Use ParkingLotBuilder to create an instance — don't call the constructor directly.
 *
 * Compatibility rules:
 *   BIKE  → SMALL, MEDIUM, LARGE
 *   CAR   → MEDIUM, LARGE
 *   BUS   → LARGE only
 *
 * A vehicle is billed at its requested slot type even if placed in a larger slot.
 */
public final class ParkingLot {

    private static final Map<VehicleType, List<SlotType>> COMPATIBLE_SLOTS = new EnumMap<>(VehicleType.class);

    static {
        COMPATIBLE_SLOTS.put(VehicleType.BIKE, List.of(SlotType.SMALL, SlotType.MEDIUM, SlotType.LARGE));
        COMPATIBLE_SLOTS.put(VehicleType.CAR,  List.of(SlotType.MEDIUM, SlotType.LARGE));
        COMPATIBLE_SLOTS.put(VehicleType.BUS,  List.of(SlotType.LARGE));
    }

    private final String name;
    private final List<ParkingLevel> levels;
    private final Set<String> gates;
    private final SlotAssignmentStrategy slotStrategy;
    private final PricingStrategy pricingStrategy;

    ParkingLot(String name, List<ParkingLevel> levels, Set<String> gates,
               SlotAssignmentStrategy slotStrategy, PricingStrategy pricingStrategy) {
        this.name           = name;
        this.levels         = levels;
        this.gates          = gates;
        this.slotStrategy   = slotStrategy;
        this.pricingStrategy = pricingStrategy;
    }

    public Ticket park(Vehicle vehicle, LocalDateTime entryTime,
                       SlotType requestedType, String gateId) {
        if (!gates.contains(gateId))
            throw new IllegalArgumentException("Unknown gate: " + gateId);

        // Try compatible slot types starting from the requested size
        List<SlotType> candidates = COMPATIBLE_SLOTS.get(vehicle.getType()).stream()
                .filter(t -> t.size >= requestedType.size)
                .collect(Collectors.toList());

        for (SlotType type : candidates) {
            List<ParkingSlot> available = levels.stream()
                    .flatMap(l -> l.availableSlots(type).stream())
                    .collect(Collectors.toList());

            Optional<ParkingSlot> slot = slotStrategy.findBestSlot(available, gateId);
            if (slot.isPresent()) {
                slot.get().occupy(vehicle);
                return new Ticket(vehicle, slot.get(), requestedType, gateId, entryTime);
            }
        }

        throw new NoSlotAvailableException(vehicle.getType(), requestedType);
    }

    public PaymentReceipt exit(Ticket ticket) {
        ParkingSlot slot = ticket.getSlot();
        if (slot.isAvailable()) throw new InvalidTicketException(ticket.getTicketId());

        LocalDateTime exitTime = LocalDateTime.now();
        long minutes = Math.max(0, Duration.between(ticket.getEntryTime(), exitTime).toMinutes());
        double amount = pricingStrategy.calculateAmount(ticket.getRequestedType(), minutes);
        slot.vacate();

        return new PaymentReceipt(ticket, exitTime, minutes, amount);
    }

    // Snapshot of how many slots of each type are still free
    public Map<SlotType, Long> availability() {
        return levels.stream()
                .flatMap(l -> l.getAllSlots().stream())
                .filter(ParkingSlot::isAvailable)
                .collect(Collectors.groupingBy(ParkingSlot::getType, Collectors.counting()));
    }

    public String getName() { return name; }
}
