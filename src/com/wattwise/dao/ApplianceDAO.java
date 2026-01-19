package com.wattwise.dao;

import com.wattwise.models.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Appliance operations.
 * Supports CRUD, soft delete, and search functionality.
 */
public class ApplianceDAO {
    private Connection connection;
    private CategoryDAO categoryDAO;

    public ApplianceDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Create a new appliance.
     */
    public boolean insert(Appliance appliance) {
        String sql = "INSERT INTO appliances (code, name, base_watts, category_id, appliance_type, is_active, is_on) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, appliance.getCode());
            stmt.setString(2, appliance.getName());
            stmt.setInt(3, appliance.getBaseWatts());
            stmt.setInt(4, appliance.getCategory().getId());
            stmt.setString(5, appliance.getApplianceType());
            stmt.setBoolean(6, appliance.isActive());
            stmt.setBoolean(7, appliance.isOn());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    appliance.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update an existing appliance.
     */
    public boolean update(Appliance appliance) {
        String sql = "UPDATE appliances SET code = ?, name = ?, base_watts = ?, category_id = ?, appliance_type = ?, is_on = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, appliance.getCode());
            stmt.setString(2, appliance.getName());
            stmt.setInt(3, appliance.getBaseWatts());
            stmt.setInt(4, appliance.getCategory().getId());
            stmt.setString(5, appliance.getApplianceType());
            stmt.setBoolean(6, appliance.isOn());
            stmt.setInt(7, appliance.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Soft delete - sets is_active to false instead of removing.
     */
    public boolean softDelete(int id) {
        String sql = "UPDATE appliances SET is_active = FALSE, is_on = FALSE WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Restore a soft-deleted appliance.
     */
    public boolean restore(int id) {
        String sql = "UPDATE appliances SET is_active = TRUE WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update appliance on/off status.
     */
    public boolean updateStatus(int id, boolean isOn) {
        String sql = "UPDATE appliances SET is_on = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, isOn);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Find appliance by ID.
     */
    public Appliance findById(int id) {
        String sql = "SELECT * FROM appliances WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAppliance(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Find all active appliances.
     */
    public List<Appliance> findAllActive() {
        return findByActiveStatus(true);
    }

    /**
     * Find all appliances (including soft-deleted).
     */
    public List<Appliance> findAll() {
        List<Appliance> appliances = new ArrayList<>();
        String sql = "SELECT * FROM appliances ORDER BY name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                appliances.add(mapResultSetToAppliance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appliances;
    }

    private List<Appliance> findByActiveStatus(boolean isActive) {
        List<Appliance> appliances = new ArrayList<>();
        String sql = "SELECT * FROM appliances WHERE is_active = ? ORDER BY name";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, isActive);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                appliances.add(mapResultSetToAppliance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appliances;
    }

    /**
     * Find all appliances that are currently ON.
     */
    public List<Appliance> findAllOn() {
        List<Appliance> appliances = new ArrayList<>();
        String sql = "SELECT * FROM appliances WHERE is_active = TRUE AND is_on = TRUE ORDER BY name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                appliances.add(mapResultSetToAppliance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appliances;
    }

    /**
     * Search appliances by name (partial match).
     */
    public List<Appliance> search(String keyword) {
        List<Appliance> appliances = new ArrayList<>();
        String sql = "SELECT * FROM appliances WHERE is_active = TRUE AND (name LIKE ? OR code LIKE ?) ORDER BY name";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                appliances.add(mapResultSetToAppliance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appliances;
    }

    /**
     * Check if appliance code already exists.
     */
    public boolean codeExists(String code) {
        String sql = "SELECT COUNT(*) FROM appliances WHERE code = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, code.toUpperCase());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Map ResultSet row to Appliance object.
     */
    private Appliance mapResultSetToAppliance(ResultSet rs) throws SQLException {
        String applianceType = rs.getString("appliance_type");
        Category category = categoryDAO.findById(rs.getInt("category_id"));

        Appliance appliance;
        if ("VARIABLE".equals(applianceType)) {
            appliance = new VariableLoadAppliance();
        } else {
            appliance = new ConstantLoadAppliance();
        }

        appliance.setId(rs.getInt("id"));
        appliance.setCode(rs.getString("code"));
        appliance.setName(rs.getString("name"));
        appliance.setBaseWatts(rs.getInt("base_watts"));
        appliance.setCategory(category);
        appliance.setActive(rs.getBoolean("is_active"));
        appliance.setOn(rs.getBoolean("is_on"));
        appliance.setCreatedAt(rs.getTimestamp("created_at"));
        appliance.setUpdatedAt(rs.getTimestamp("updated_at"));

        return appliance;
    }
}
