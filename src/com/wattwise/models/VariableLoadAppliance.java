package com.wattwise.models;

/**
 * Represents appliances with variable power consumption based on mode.
 * Examples: Air Conditioner, Heater, Washing Machine
 */
public class VariableLoadAppliance extends Appliance {
    private PowerMode currentMode;

    public VariableLoadAppliance() {
        super();
        this.currentMode = PowerMode.MEDIUM;
    }

    public VariableLoadAppliance(String code, String name, int baseWatts, Category category) {
        super(code, name, baseWatts, category);
        this.currentMode = PowerMode.MEDIUM;
    }

    public VariableLoadAppliance(String code, String name, int baseWatts, Category category, PowerMode mode) {
        super(code, name, baseWatts, category);
        this.currentMode = mode;
    }

    /**
     * Variable load appliances draw wattage based on their current mode.
     * LOW = 50% of base watts
     * MEDIUM = 100% of base watts
     * HIGH = 150% of base watts
     */
    @Override
    public double calculateCurrentWattage() {
        if (!isOn) {
            return 0;
        }
        return baseWatts * currentMode.getMultiplier();
    }

    @Override
    public String getApplianceType() {
        return "VARIABLE";
    }

    public PowerMode getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(PowerMode mode) {
        this.currentMode = mode;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %dW [%s mode]", name, code, baseWatts, currentMode);
    }
}
