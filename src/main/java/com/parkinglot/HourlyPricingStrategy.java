package com.parkinglot;

import java.util.EnumMap;
import java.util.Map;

// Charges per hour, rounded up. Default rates: SMALL=₹20, MEDIUM=₹40, LARGE=₹80
public class HourlyPricingStrategy implements PricingStrategy {

    private final Map<SlotType, Double> rates;

    public HourlyPricingStrategy(Map<SlotType, Double> rates) {
        for (SlotType t : SlotType.values())
            if (!rates.containsKey(t)) throw new IllegalArgumentException("Missing rate for: " + t);
        this.rates = new EnumMap<>(rates);
    }

    public static HourlyPricingStrategy defaultRates() {
        Map<SlotType, Double> r = new EnumMap<>(SlotType.class);
        r.put(SlotType.SMALL,  20.0);
        r.put(SlotType.MEDIUM, 40.0);
        r.put(SlotType.LARGE,  80.0);
        return new HourlyPricingStrategy(r);
    }

    @Override
    public double calculateAmount(SlotType type, long durationMinutes) {
        long hours = Math.max(1, (long) Math.ceil(durationMinutes / 60.0));
        return rates.get(type) * hours;
    }

    public Map<SlotType, Double> getRates() { return rates; }
}
