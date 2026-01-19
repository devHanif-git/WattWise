package com.wattwise.dao;

import com.wattwise.models.PowerSettings;
import com.wattwise.models.PowerSettings.CutoffBehavior;
import java.sql.*;

/**
 * Data Access Object for PowerSettings operations.
 */
public class PowerSettingsDAO {
    private Connection connection;

    public PowerSettingsDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get the current power settings (there should only be one row).
     */
    public PowerSettings getSettings() {
        String sql = "SELECT * FROM power_settings ORDER BY id DESC LIMIT 1";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return mapResultSetToSettings(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Return default settings if none found
        return new PowerSettings();
    }

    /**
     * Update power settings.
     */
    public boolean update(PowerSettings settings) {
        String sql = "UPDATE power_settings SET max_load_watts = ?, cutoff_behavior = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, settings.getMaxLoadWatts());
            stmt.setString(2, settings.getCutoffBehavior().name());
            stmt.setInt(3, settings.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Insert new power settings (for initial setup).
     */
    public boolean insert(PowerSettings settings) {
        String sql = "INSERT INTO power_settings (max_load_watts, cutoff_behavior) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, settings.getMaxLoadWatts());
            stmt.setString(2, settings.getCutoffBehavior().name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    settings.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private PowerSettings mapResultSetToSettings(ResultSet rs) throws SQLException {
        PowerSettings settings = new PowerSettings();
        settings.setId(rs.getInt("id"));
        settings.setMaxLoadWatts(rs.getInt("max_load_watts"));
        settings.setCutoffBehavior(CutoffBehavior.valueOf(rs.getString("cutoff_behavior")));
        settings.setCreatedAt(rs.getTimestamp("created_at"));
        return settings;
    }
}
