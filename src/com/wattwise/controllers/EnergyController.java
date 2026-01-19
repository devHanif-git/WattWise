package com.wattwise.controllers;

import com.wattwise.dao.*;
import com.wattwise.models.*;
import com.wattwise.models.PowerSettings.CutoffBehavior;
import com.wattwise.models.UsageLog.EventType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core calculation component for energy management.
 * Handles the "Safety Cutoff" logic when total load exceeds max limit.
 */
public class EnergyController {
    private ApplianceDAO applianceDAO;
    private PowerSettingsDAO settingsDAO;
    private UsageLogDAO logDAO;
    private PowerSettings settings;

    // Result class for turn-on operations
    public static class TurnOnResult {
        private boolean success;
        private String message;
        private List<Appliance> shutdownAppliances;

        public TurnOnResult(boolean success, String message) {
            this.success = success;
            this.message = message;
            this.shutdownAppliances = new ArrayList<>();
        }

        public TurnOnResult(boolean success, String message, List<Appliance> shutdownAppliances) {
            this.success = success;
            this.message = message;
            this.shutdownAppliances = shutdownAppliances;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public List<Appliance> getShutdownAppliances() { return shutdownAppliances; }
    }

    public EnergyController() {
        this.applianceDAO = new ApplianceDAO();
        this.settingsDAO = new PowerSettingsDAO();
        this.logDAO = new UsageLogDAO();
        refreshSettings();
    }

    /**
     * Refresh settings from database.
     */
    public void refreshSettings() {
        this.settings = settingsDAO.getSettings();
    }

    /**
     * Get current total load from all ON appliances.
     */
    public double getCurrentLoad() {
        List<Appliance> onAppliances = applianceDAO.findAllOn();
        return onAppliances.stream()
                .mapToDouble(Appliance::calculateCurrentWattage)
                .sum();
    }

    /**
     * Get maximum allowed load.
     */
    public int getMaxLoad() {
        return settings.getMaxLoadWatts();
    }

    /**
     * Get current load as percentage of max.
     */
    public double getLoadPercentage() {
        return (getCurrentLoad() / getMaxLoad()) * 100;
    }

    /**
     * Attempt to turn on an appliance with safety checks.
     * Implements the core calculation/cutoff algorithm.
     */
    public TurnOnResult turnOn(Appliance appliance) {
        double currentLoad = getCurrentLoad();
        double applianceWatts = appliance.getBaseWatts(); // Use base watts for estimation
        double newLoad = currentLoad + applianceWatts;
        int maxLoad = settings.getMaxLoadWatts();

        // Case 1: Within limits - allow turn on
        if (newLoad <= maxLoad) {
            appliance.turnOn();
            applianceDAO.updateStatus(appliance.getId(), true);
            logDAO.insert(new UsageLog(appliance.getId(), EventType.ON, applianceWatts));
            return new TurnOnResult(true,
                String.format("%s turned ON. Current load: %.0fW / %dW",
                    appliance.getName(), newLoad, maxLoad));
        }

        // Case 2: Would exceed limit - check cutoff behavior
        if (settings.getCutoffBehavior() == CutoffBehavior.BLOCK) {
            return new TurnOnResult(false,
                String.format("Cannot turn on %s (%.0fW). Would exceed limit of %dW.\nCurrent load: %.0fW",
                    appliance.getName(), applianceWatts, maxLoad, currentLoad));
        }

        // Case 3: AUTO_SHUTDOWN mode - try to free up capacity
        return attemptAutoShutdown(appliance, currentLoad, applianceWatts, maxLoad);
    }

    /**
     * Auto-shutdown lower priority devices to make room.
     */
    private TurnOnResult attemptAutoShutdown(Appliance appliance, double currentLoad,
                                              double applianceWatts, int maxLoad) {
        int appliancePriority = appliance.getCategory().getPriorityLevel();

        // Get candidates for shutdown (lower priority = higher number)
        List<Appliance> candidates = applianceDAO.findAllOn().stream()
                .filter(a -> a.getId() != appliance.getId())
                .filter(a -> a.getCategory().getPriorityLevel() > appliancePriority)
                .sorted(Comparator
                    .comparingInt((Appliance a) -> a.getCategory().getPriorityLevel()).reversed()
                    .thenComparingDouble(Appliance::calculateCurrentWattage).reversed())
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            return new TurnOnResult(false,
                String.format("Cannot turn on %s. No lower-priority devices available to shutdown.",
                    appliance.getName()));
        }

        List<Appliance> toShutdown = new ArrayList<>();
        double freedWatts = 0;

        for (Appliance candidate : candidates) {
            toShutdown.add(candidate);
            freedWatts += candidate.calculateCurrentWattage();

            if ((currentLoad - freedWatts + applianceWatts) <= maxLoad) {
                // We have enough room now - perform shutdowns
                for (Appliance a : toShutdown) {
                    a.turnOff();
                    applianceDAO.updateStatus(a.getId(), false);
                    logDAO.insert(new UsageLog(a.getId(), EventType.AUTO_SHUTDOWN, a.calculateCurrentWattage()));
                }

                // Turn on the requested appliance
                appliance.turnOn();
                applianceDAO.updateStatus(appliance.getId(), true);
                logDAO.insert(new UsageLog(appliance.getId(), EventType.ON, applianceWatts));

                String shutdownNames = toShutdown.stream()
                        .map(Appliance::getName)
                        .collect(Collectors.joining(", "));

                return new TurnOnResult(true,
                    String.format("%s turned ON.\nAuto-shutdown: %s\nCurrent load: %.0fW / %dW",
                        appliance.getName(), shutdownNames,
                        currentLoad - freedWatts + applianceWatts, maxLoad),
                    toShutdown);
            }
        }

        // Not enough devices to shutdown
        return new TurnOnResult(false,
            String.format("Cannot turn on %s (%.0fW). Not enough low-priority devices to free up %.0fW.",
                appliance.getName(), applianceWatts,
                applianceWatts - (maxLoad - currentLoad)));
    }

    /**
     * Turn off an appliance.
     */
    public void turnOff(Appliance appliance) {
        double wattsUsed = appliance.calculateCurrentWattage();
        appliance.turnOff();
        applianceDAO.updateStatus(appliance.getId(), false);
        logDAO.insert(new UsageLog(appliance.getId(), EventType.OFF, wattsUsed));
    }

    /**
     * Get power settings.
     */
    public PowerSettings getSettings() {
        return settings;
    }

    /**
     * Update power settings.
     */
    public boolean updateSettings(int maxLoad, CutoffBehavior behavior) {
        settings.setMaxLoadWatts(maxLoad);
        settings.setCutoffBehavior(behavior);
        return settingsDAO.update(settings);
    }
}
