package com.parkinglot.integration;

import com.parkinglot.*;
import com.parkinglot.exception.NoSlotAvailableException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotIntegrationTest {

    private static final LocalDateTime ENTRY = LocalDateTime.of(2024, 6, 1, 9, 0, 0);

    @Test
    void lotCreatedViaBuilder() {
        ParkingLot lot = singleLevelLot();
        assertNotNull(lot);
        assertEquals("TestLot", lot.getName());
    }

    @Test
    void customPricingIsRespected() {
        Map<SlotType, Double> rates = new EnumMap<>(SlotType.class);
        rates.put(SlotType.SMALL, 5.0);
        rates.put(SlotType.MEDIUM, 10.0);
        rates.put(SlotType.LARGE, 25.0);

        ParkingLot lot = new ParkingLotBuilder("CustomLot")
                .addLevel(1, Map.of(SlotType.SMALL, 1, SlotType.MEDIUM, 1, SlotType.LARGE, 1))
                .addGate("G1")
                .addDistance("L1-SMALL-1",  "G1", 10)
                .addDistance("L1-MEDIUM-1", "G1", 20)
                .addDistance("L1-LARGE-1",  "G1", 30)
                .pricingStrategy(new HourlyPricingStrategy(rates))
                .build();

        Ticket ticket = lot.park(new Vehicle("B1", VehicleType.BIKE), ENTRY, SlotType.SMALL, "G1");
        PaymentReceipt receipt = lot.exit(ticket);
        assertEquals(0.0, receipt.getAmountCharged() % 5.0, 0.001); // multiple of ₹5
    }

    @Test
    void vehicleEscalatesToLevel2WhenLevel1Full() {
        ParkingLot lot = new ParkingLotBuilder("MultiLevel")
                .addLevel(1, Map.of(SlotType.SMALL, 1, SlotType.MEDIUM, 0, SlotType.LARGE, 0))
                .addLevel(2, Map.of(SlotType.SMALL, 1, SlotType.MEDIUM, 0, SlotType.LARGE, 0))
                .addGate("GATE_A")
                .addDistance("L1-SMALL-1", "GATE_A", 10)
                .addDistance("L2-SMALL-1", "GATE_A", 110)
                .build();

        Ticket t1 = lot.park(new Vehicle("B1", VehicleType.BIKE), ENTRY, SlotType.SMALL, "GATE_A");
        Ticket t2 = lot.park(new Vehicle("B2", VehicleType.BIKE), ENTRY, SlotType.SMALL, "GATE_A");
        assertEquals(1, t1.getSlot().getLevel());
        assertEquals(2, t2.getSlot().getLevel());
    }

    @Test
    void busFailsWhenNoLargeSlots() {
        ParkingLot lot = new ParkingLotBuilder("NoBusLot")
                .addLevel(1, Map.of(SlotType.SMALL, 2, SlotType.MEDIUM, 2, SlotType.LARGE, 0))
                .addGate("G1")
                .addDistance("L1-SMALL-1",  "G1", 10).addDistance("L1-SMALL-2",  "G1", 20)
                .addDistance("L1-MEDIUM-1", "G1", 15).addDistance("L1-MEDIUM-2", "G1", 25)
                .build();

        assertThrows(NoSlotAvailableException.class,
                () -> lot.park(new Vehicle("BUS1", VehicleType.BUS), ENTRY, SlotType.LARGE, "G1"));
    }

    @Test
    void fullFlow_parkExitRePark() {
        ParkingLot lot = singleLevelLot();
        Vehicle car = new Vehicle("KA01AB9999", VehicleType.CAR);

        Ticket ticket = lot.park(car, ENTRY, SlotType.MEDIUM, "GATE_A");
        assertFalse(ticket.getSlot().isAvailable());

        PaymentReceipt receipt = lot.exit(ticket);
        assertTrue(receipt.getAmountCharged() >= 0);
        assertTrue(ticket.getSlot().isAvailable()); // slot freed

        // another car can take the same spot
        assertNotNull(lot.park(new Vehicle("KA02XY0001", VehicleType.CAR), ENTRY, SlotType.MEDIUM, "GATE_A"));
    }

    @Test
    void builderRequiresAtLeastOneGate() {
        assertThrows(IllegalStateException.class, () ->
                new ParkingLotBuilder("Bad")
                        .addLevel(1, Map.of(SlotType.SMALL, 1, SlotType.MEDIUM, 1, SlotType.LARGE, 1))
                        .build()
        );
    }

    @Test
    void builderRequiresAtLeastOneLevel() {
        assertThrows(IllegalStateException.class, () ->
                new ParkingLotBuilder("Bad").addGate("G1").build()
        );
    }

    private ParkingLot singleLevelLot() {
        return new ParkingLotBuilder("TestLot")
                .addLevel(1, Map.of(SlotType.SMALL, 3, SlotType.MEDIUM, 2, SlotType.LARGE, 1))
                .addGate("GATE_A").addGate("GATE_B")
                .addDistance("L1-SMALL-1",  "GATE_A", 10).addDistance("L1-SMALL-1",  "GATE_B", 50)
                .addDistance("L1-SMALL-2",  "GATE_A", 20).addDistance("L1-SMALL-2",  "GATE_B", 40)
                .addDistance("L1-SMALL-3",  "GATE_A", 30).addDistance("L1-SMALL-3",  "GATE_B", 30)
                .addDistance("L1-MEDIUM-1", "GATE_A", 15).addDistance("L1-MEDIUM-1", "GATE_B", 35)
                .addDistance("L1-MEDIUM-2", "GATE_A", 25).addDistance("L1-MEDIUM-2", "GATE_B", 25)
                .addDistance("L1-LARGE-1",  "GATE_A", 40).addDistance("L1-LARGE-1",  "GATE_B", 10)
                .build();
    }
}
