package com.wattwise.models;

/**
 * Enum representing power modes for variable load appliances.
 * Each mode has a multiplier that affects the base wattage.
 */
public enum PowerMode {
    LOW(0.5),
    MEDIUM(1.0),
    HIGH(1.5);

    private final double multiplier;

    PowerMode(double multiplier) {
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
