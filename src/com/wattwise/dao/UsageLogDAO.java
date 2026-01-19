package com.wattwise.dao;

import com.wattwise.models.UsageLog;
import com.wattwise.models.UsageLog.EventType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for UsageLog operations.
 */
public class UsageLogDAO {
    private Connection connection;

    public UsageLogDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Insert a new usage log entry.
     */
    public boolean insert(UsageLog log) {
        String sql = "INSERT INTO usage_logs (appliance_id, duration_minutes, watts_used, event_type) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, log.getApplianceId());
            stmt.setInt(2, log.getDurationMinutes());
            stmt.setDouble(3, log.getWattsUsed());
            stmt.setString(4, log.getEventType().name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    log.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get recent logs for an appliance.
     */
    public List<UsageLog> findByApplianceId(int applianceId, int limit) {
        List<UsageLog> logs = new ArrayList<>();
        String sql = "SELECT ul.*, a.name as appliance_name FROM usage_logs ul " +
                     "JOIN appliances a ON ul.appliance_id = a.id " +
                     "WHERE ul.appliance_id = ? ORDER BY ul.timestamp DESC LIMIT ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, applianceId);
            stmt.setInt(2, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    /**
     * Get all recent logs.
     */
    public List<UsageLog> findRecent(int limit) {
        List<UsageLog> logs = new ArrayList<>();
        String sql = "SELECT ul.*, a.name as appliance_name FROM usage_logs ul " +
                     "JOIN appliances a ON ul.appliance_id = a.id " +
                     "ORDER BY ul.timestamp DESC LIMIT ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    /**
     * Get usage summary by appliance (total watts used).
     */
    public List<Object[]> getUsageSummary() {
        List<Object[]> summary = new ArrayList<>();
        String sql = "SELECT a.name, SUM(ul.watts_used) as total_watts, COUNT(*) as event_count " +
                     "FROM usage_logs ul " +
                     "JOIN appliances a ON ul.appliance_id = a.id " +
                     "GROUP BY a.id, a.name " +
                     "ORDER BY total_watts DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                summary.add(new Object[]{
                    rs.getString("name"),
                    rs.getDouble("total_watts"),
                    rs.getInt("event_count")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return summary;
    }

    /**
     * Get auto-shutdown events count.
     */
    public int getAutoShutdownCount() {
        String sql = "SELECT COUNT(*) FROM usage_logs WHERE event_type = 'AUTO_SHUTDOWN'";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private UsageLog mapResultSetToLog(ResultSet rs) throws SQLException {
        UsageLog log = new UsageLog();
        log.setId(rs.getInt("id"));
        log.setApplianceId(rs.getInt("appliance_id"));
        log.setTimestamp(rs.getTimestamp("timestamp"));
        log.setDurationMinutes(rs.getInt("duration_minutes"));
        log.setWattsUsed(rs.getDouble("watts_used"));
        log.setEventType(EventType.valueOf(rs.getString("event_type")));
        log.setApplianceName(rs.getString("appliance_name"));
        return log;
    }
}
