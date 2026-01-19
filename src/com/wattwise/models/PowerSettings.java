package com.wattwise.models;

import java.sql.Timestamp;

/**
 * Represents the system power configuration.
 * Stores max load limit and cutoff behavior.
 */
public class PowerSettings {

    public enum CutoffBehavior {
        BLOCK,
        AUTO_SHUTDOWN
    }

    private int id;
    private int maxLoadWatts;
    private CutoffBehavior cutoffBehavior;
    private Timestamp createdAt;

    public PowerSettings() {
        this.maxLoadWatts = 3000;
        this.cutoffBehavior = CutoffBehavior.BLOCK;
    }

    public PowerSettings(int id, int maxLoadWatts, CutoffBehavior cutoffBehavior) {
        this.id = id;
        setMaxLoadWatts(maxLoadWatts);
        this.cutoffBehavior = cutoffBehavior;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMaxLoadWatts() {
        return maxLoadWatts;
    }

    public void setMaxLoadWatts(int maxLoadWatts) {
        if (maxLoadWatts <= 0) {
            throw new IllegalArgumentException("Max load watts must be positive");
        }
        this.maxLoadWatts = maxLoadWatts;
    }

    public CutoffBehavior getCutoffBehavior() {
        return cutoffBehavior;
    }

    public void setCutoffBehavior(CutoffBehavior cutoffBehavior) {
        this.cutoffBehavior = cutoffBehavior;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
