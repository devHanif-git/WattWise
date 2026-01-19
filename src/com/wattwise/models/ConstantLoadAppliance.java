package com.wattwise.models;

/**
 * Represents appliances with fixed power consumption.
 * Examples: Light bulbs, Fans, Desktop PCs
 */
public class ConstantLoadAppliance extends Appliance {

    public ConstantLoadAppliance() {
        super();
    }

    public ConstantLoadAppliance(String code, String name, int baseWatts, Category category) {
        super(code, name, baseWatts, category);
    }

    /**
     * Constant load appliances always draw their base wattage when on.
     */
    @Override
    public double calculateCurrentWattage() {
        return isOn ? baseWatts : 0;
    }

    @Override
    public String getApplianceType() {
        return "CONSTANT";
    }
}
