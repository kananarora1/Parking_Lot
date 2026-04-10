package com.parkinglot.strategy;

import com.parkinglot.HourlyPricingStrategy;
import com.parkinglot.SlotType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HourlyPricingStrategyTest {

    private HourlyPricingStrategy strategy;

    @BeforeEach
    void setUp() { strategy = HourlyPricingStrategy.defaultRates(); }

    @Test
    void minimumChargeIsOneHour() {
        assertEquals(20.0, strategy.calculateAmount(SlotType.SMALL, 10));
    }

    @Test
    void exactOneHour() {
        assertEquals(20.0, strategy.calculateAmount(SlotType.SMALL, 60));
    }

    @Test
    void partialHourRoundsUp() {
        assertEquals(40.0, strategy.calculateAmount(SlotType.SMALL, 61)); // 2 hours
    }

    @ParameterizedTest
    @CsvSource({
            "SMALL,  60,  20.0",
            "SMALL,  120, 40.0",
            "MEDIUM, 60,  40.0",
            "MEDIUM, 90,  80.0",
            "LARGE,  60,  80.0",
            "LARGE,  180, 240.0",
    })
    void rateTable(SlotType type, long minutes, double expected) {
        assertEquals(expected, strategy.calculateAmount(type, minutes));
    }

    @Test
    void zeroDurationBillsOneHour() {
        assertEquals(40.0, strategy.calculateAmount(SlotType.MEDIUM, 0));
    }

    @Test
    void throwsWhenRateMissing() {
        Map<SlotType, Double> incomplete = new EnumMap<>(SlotType.class);
        incomplete.put(SlotType.SMALL, 20.0);
        incomplete.put(SlotType.MEDIUM, 40.0);
        assertThrows(IllegalArgumentException.class, () -> new HourlyPricingStrategy(incomplete));
    }

    @Test
    void customRatesAreUsed() {
        Map<SlotType, Double> custom = new EnumMap<>(SlotType.class);
        custom.put(SlotType.SMALL, 10.0);
        custom.put(SlotType.MEDIUM, 20.0);
        custom.put(SlotType.LARGE, 50.0);
        HourlyPricingStrategy s = new HourlyPricingStrategy(custom);
        assertEquals(10.0, s.calculateAmount(SlotType.SMALL, 60));
        assertEquals(50.0, s.calculateAmount(SlotType.LARGE, 60));
    }
}
