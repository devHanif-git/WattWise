package com.wattwise.models;

import java.sql.Timestamp;

/**
 * Abstract base class representing a home appliance.
 * Demonstrates inheritance - subclasses implement calculateCurrentWattage() differently.
 */
public abstract class Appliance {
    protected int id;
    protected String code;
    protected String name;
    protected int baseWatts;
    protected Category category;
    protected boolean isActive;
    protected boolean isOn;
    protected Timestamp createdAt;
    protected Timestamp updatedAt;

    public Appliance() {
        this.isActive = true;
        this.isOn = false;
    }

    public Appliance(String code, String name, int baseWatts, Category category) {
        this();
        setCode(code);
        setName(name);
        setBaseWatts(baseWatts);
        this.category = category;
    }

    /**
     * Calculates the current power consumption.
     * Polymorphism: ConstantLoadAppliance returns baseWatts,
     * VariableLoadAppliance returns baseWatts * mode multiplier.
     */
    public abstract double calculateCurrentWattage();

    /**
     * Returns the appliance type for database storage.
     */
    public abstract String getApplianceType();

    public void turnOn() {
        this.isOn = true;
    }

    public void turnOff() {
        this.isOn = false;
    }

    // Getters and Setters with validation (Encapsulation)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Appliance code cannot be empty");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Appliance name cannot be empty");
        }
        this.name = name.trim();
    }

    public int getBaseWatts() {
        return baseWatts;
    }

    public void setBaseWatts(int baseWatts) {
        if (baseWatts <= 0) {
            throw new IllegalArgumentException("Base watts must be positive");
        }
        this.baseWatts = baseWatts;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isOn() {
        return isOn;
    }

    public void setOn(boolean on) {
        isOn = on;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %dW", name, code, baseWatts);
    }
}
