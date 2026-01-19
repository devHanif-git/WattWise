package com.wattwise.models;

import java.sql.Timestamp;

/**
 * Represents a usage log entry for tracking appliance events.
 */
public class UsageLog {

    public enum EventType {
        ON,
        OFF,
        AUTO_SHUTDOWN
    }

    private int id;
    private int applianceId;
    private Timestamp timestamp;
    private int durationMinutes;
    private double wattsUsed;
    private EventType eventType;

    // Transient field for display purposes
    private String applianceName;

    public UsageLog() {}

    public UsageLog(int applianceId, EventType eventType) {
        this.applianceId = applianceId;
        this.eventType = eventType;
        this.timestamp = new Timestamp(System.currentTimeMillis());
    }

    public UsageLog(int applianceId, EventType eventType, double wattsUsed) {
        this(applianceId, eventType);
        this.wattsUsed = wattsUsed;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getApplianceId() {
        return applianceId;
    }

    public void setApplianceId(int applianceId) {
        this.applianceId = applianceId;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public double getWattsUsed() {
        return wattsUsed;
    }

    public void setWattsUsed(double wattsUsed) {
        this.wattsUsed = wattsUsed;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public String getApplianceName() {
        return applianceName;
    }

    public void setApplianceName(String applianceName) {
        this.applianceName = applianceName;
    }
}
