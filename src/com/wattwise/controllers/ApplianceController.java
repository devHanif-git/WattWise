package com.wattwise.controllers;

import com.wattwise.dao.ApplianceDAO;
import com.wattwise.dao.CategoryDAO;
import com.wattwise.models.*;

import java.util.List;

/**
 * Controller for appliance CRUD operations.
 */
public class ApplianceController {
    private ApplianceDAO applianceDAO;
    private CategoryDAO categoryDAO;

    public ApplianceController() {
        this.applianceDAO = new ApplianceDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Create a new appliance.
     */
    public boolean createAppliance(String code, String name, int baseWatts,
                                   int categoryId, String applianceType) {
        Category category = categoryDAO.findById(categoryId);
        if (category == null) {
            return false;
        }

        if (applianceDAO.codeExists(code)) {
            return false;
        }

        Appliance appliance;
        if ("VARIABLE".equals(applianceType)) {
            appliance = new VariableLoadAppliance(code, name, baseWatts, category);
        } else {
            appliance = new ConstantLoadAppliance(code, name, baseWatts, category);
        }

        return applianceDAO.insert(appliance);
    }

    /**
     * Update an existing appliance.
     */
    public boolean updateAppliance(int id, String code, String name, int baseWatts,
                                   int categoryId, String applianceType) {
        Appliance existing = applianceDAO.findById(id);
        if (existing == null) {
            return false;
        }

        Category category = categoryDAO.findById(categoryId);
        if (category == null) {
            return false;
        }

        // Create new appliance of correct type
        Appliance appliance;
        if ("VARIABLE".equals(applianceType)) {
            appliance = new VariableLoadAppliance(code, name, baseWatts, category);
        } else {
            appliance = new ConstantLoadAppliance(code, name, baseWatts, category);
        }
        appliance.setId(id);
        appliance.setOn(existing.isOn());
        appliance.setActive(existing.isActive());

        return applianceDAO.update(appliance);
    }

    /**
     * Soft delete an appliance.
     */
    public boolean deleteAppliance(int id) {
        return applianceDAO.softDelete(id);
    }

    /**
     * Restore a soft-deleted appliance.
     */
    public boolean restoreAppliance(int id) {
        return applianceDAO.restore(id);
    }

    /**
     * Get all active appliances.
     */
    public List<Appliance> getAllAppliances() {
        return applianceDAO.findAllActive();
    }

    /**
     * Get appliance by ID.
     */
    public Appliance getAppliance(int id) {
        return applianceDAO.findById(id);
    }

    /**
     * Search appliances by keyword.
     */
    public List<Appliance> searchAppliances(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllAppliances();
        }
        return applianceDAO.search(keyword.trim());
    }

    /**
     * Get all categories.
     */
    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    /**
     * Check if code exists.
     */
    public boolean codeExists(String code) {
        return applianceDAO.codeExists(code);
    }
}
