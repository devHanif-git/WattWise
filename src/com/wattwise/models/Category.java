package com.wattwise.models;

/**
 * Represents an appliance category with priority level.
 * Priority: 1 = Critical (never auto-shutdown), 2 = High, 3 = Low (first to shutdown)
 */
public class Category {
    private int id;
    private String name;
    private int priorityLevel;

    public Category() {}

    public Category(int id, String name, int priorityLevel) {
        this.id = id;
        setName(name);
        setPriorityLevel(priorityLevel);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }
        this.name = name.trim();
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(int priorityLevel) {
        if (priorityLevel < 1 || priorityLevel > 3) {
            throw new IllegalArgumentException("Priority level must be between 1 and 3");
        }
        this.priorityLevel = priorityLevel;
    }

    @Override
    public String toString() {
        return name;
    }
}
