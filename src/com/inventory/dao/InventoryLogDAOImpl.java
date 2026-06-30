package com.inventory.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.inventory.database.DatabaseConnection;
import com.inventory.model.InventoryLog;

/**
 * JDBC Implementation of the InventoryLogDAO interface.
 * Implements logging and retrieval of inventory adjustments.
 */
public class InventoryLogDAOImpl implements InventoryLogDAO {

    @Override
    public boolean addLog(InventoryLog log) {
        String sql = "INSERT INTO inventory_logs (product_id, previous_quantity, new_quantity, action) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if (log.getProductId() == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, log.getProductId());
            }
            ps.setInt(2, log.getPreviousQuantity());
            ps.setInt(3, log.getNewQuantity());
            ps.setString(4, log.getAction());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding inventory log: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<InventoryLog> getAllLogs() {
        List<InventoryLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM inventory_logs ORDER BY timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                logs.add(mapRowToLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all inventory logs: " + e.getMessage());
        }
        return logs;
    }

    @Override
    public List<InventoryLog> getLogsByProductId(int productId) {
        List<InventoryLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM inventory_logs WHERE product_id = ? ORDER BY timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRowToLog(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching logs by product ID: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Maps a ResultSet row to an InventoryLog entity.
     */
    private InventoryLog mapRowToLog(ResultSet rs) throws SQLException {
        Integer productId = rs.getInt("product_id");
        if (rs.wasNull()) {
            productId = null;
        }
        return new InventoryLog(
                rs.getInt("log_id"),
                productId,
                rs.getInt("previous_quantity"),
                rs.getInt("new_quantity"),
                rs.getString("action"),
                rs.getTimestamp("timestamp")
        );
    }
}
