package com.parkinglot.service;

import com.parkinglot.*;
import com.parkinglot.exception.InvalidTicketException;
import com.parkinglot.exception.NoSlotAvailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotServiceTest {

    private ParkingLot lot;
    private final LocalDateTime NOW = LocalDateTime.of(2024, 1, 15, 10, 0, 0);

    @BeforeEach
    void setUp() { lot = TestParkingLotBuilder.build(); }

    @Test
    void parkBikeAssignsNearestSmallSlot() {
        Ticket ticket = lot.park(new Vehicle("KA01AB1234", VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");
        assertEquals("L1-SMALL-1", ticket.getSlot().getSlotId()); // distance 10 from GATE_A
        assertEquals(SlotType.SMALL, ticket.getRequestedType());
    }

    @Test
    void parkCarAssignsNearestMediumSlot() {
        Ticket ticket = lot.park(new Vehicle("KA01CD5678", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        assertEquals("L1-MEDIUM-1", ticket.getSlot().getSlotId()); // distance 15 from GATE_A
    }

    @Test
    void parkBusAssignsNearestLargeSlot() {
        Ticket ticket = lot.park(new Vehicle("KA01EF9012", VehicleType.BUS), NOW, SlotType.LARGE, "GATE_B");
        assertEquals("L1-LARGE-1", ticket.getSlot().getSlotId()); // distance 10 from GATE_B
    }

    @Test
    void nearestSlotDependsOnGate() {
        Ticket a = lot.park(new Vehicle("B1", VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");
        Ticket b = lot.park(new Vehicle("B2", VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_B");
        assertEquals("L1-SMALL-1", a.getSlot().getSlotId()); // dist 10 from GATE_A
        assertEquals("L1-SMALL-3", b.getSlot().getSlotId()); // dist 30 from GATE_B
    }

    @Test
    void bikeEscalatesFromSmallToMediumWhenAllSmallFull() {
        // Fill all 6 SMALL slots (3 per level × 2 levels)
        for (int i = 1; i <= 6; i++)
            lot.park(new Vehicle("B" + i, VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");

        Ticket ticket = lot.park(new Vehicle("B7", VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");
        assertEquals(SlotType.MEDIUM, ticket.getSlot().getType());
        assertEquals(SlotType.SMALL, ticket.getRequestedType()); // billed at requested rate
    }

    @Test
    void carEscalatesFromMediumToLargeWhenAllMediumFull() {
        for (int i = 1; i <= 4; i++)
            lot.park(new Vehicle("C" + i, VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");

        Ticket ticket = lot.park(new Vehicle("C5", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        assertEquals(SlotType.LARGE, ticket.getSlot().getType());
        assertEquals(SlotType.MEDIUM, ticket.getRequestedType());
    }

    @Test
    void twoCarsGetDifferentSlots() {
        Ticket t1 = lot.park(new Vehicle("C1", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        Ticket t2 = lot.park(new Vehicle("C2", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        assertNotEquals(t1.getSlot().getSlotId(), t2.getSlot().getSlotId());
    }

    @Test
    void throwsWhenBusSlotsFull() {
        lot.park(new Vehicle("BUS1", VehicleType.BUS), NOW, SlotType.LARGE, "GATE_A");
        lot.park(new Vehicle("BUS2", VehicleType.BUS), NOW, SlotType.LARGE, "GATE_A");

        assertThrows(NoSlotAvailableException.class,
                () -> lot.park(new Vehicle("BUS3", VehicleType.BUS), NOW, SlotType.LARGE, "GATE_A"));
    }

    @Test
    void throwsForUnknownGate() {
        assertThrows(IllegalArgumentException.class,
                () -> lot.park(new Vehicle("C1", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_X"));
    }

    @Test
    void exitFreesSlotForReuse() {
        Ticket ticket = lot.park(new Vehicle("C1", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        String slotId = ticket.getSlot().getSlotId();
        lot.exit(ticket);

        Ticket ticket2 = lot.park(new Vehicle("C2", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        assertEquals(slotId, ticket2.getSlot().getSlotId());
    }

    @Test
    void exitReturnsReceiptWithCorrectVehicle() {
        Vehicle car = new Vehicle("KA01CD5678", VehicleType.CAR);
        Ticket ticket = lot.park(car, NOW, SlotType.MEDIUM, "GATE_A");
        PaymentReceipt receipt = lot.exit(ticket);
        assertEquals(car.getLicensePlate(), receipt.getTicket().getVehicle().getLicensePlate());
    }

    @Test
    void exitChargesAtLeastOneHour() {
        Ticket ticket = lot.park(new Vehicle("C1", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        PaymentReceipt receipt = lot.exit(ticket);
        assertTrue(receipt.getAmountCharged() >= 40.0); // MEDIUM rate ₹40/hr
    }

    @Test
    void billedAtRequestedTypeNotAssignedType() {
        // Fill all SMALL slots so bike gets a MEDIUM slot
        for (int i = 1; i <= 6; i++)
            lot.park(new Vehicle("B" + i, VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");

        Ticket ticket = lot.park(new Vehicle("B7", VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");
        assertEquals(SlotType.MEDIUM, ticket.getSlot().getType());

        PaymentReceipt receipt = lot.exit(ticket);
        assertEquals(0.0, receipt.getAmountCharged() % 20.0); // billed at SMALL rate (₹20/hr)
    }

    @Test
    void doubleExitThrows() {
        Ticket ticket = lot.park(new Vehicle("C1", VehicleType.CAR), NOW, SlotType.MEDIUM, "GATE_A");
        lot.exit(ticket);
        assertThrows(InvalidTicketException.class, () -> lot.exit(ticket));
    }

    @Test
    void availabilityReflectsParkedVehicles() {
        assertEquals(6L, lot.availability().get(SlotType.SMALL));
        assertEquals(4L, lot.availability().get(SlotType.MEDIUM));
        assertEquals(2L, lot.availability().get(SlotType.LARGE));

        lot.park(new Vehicle("B1", VehicleType.BIKE), NOW, SlotType.SMALL, "GATE_A");
        assertEquals(5L, lot.availability().get(SlotType.SMALL));
    }
}
