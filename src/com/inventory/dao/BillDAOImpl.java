package com.inventory.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.inventory.database.DatabaseConnection;
import com.inventory.model.Bill;
import com.inventory.model.BillItem;

/**
 * JDBC Implementation of the BillDAO interface.
 * Handles insertion of invoices (generating keys) and item details.
 */
public class BillDAOImpl implements BillDAO {

    @Override
    public int addBill(Bill bill) {
        String sql = "INSERT INTO bills (customer_id, total_amount, gst) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (bill.getCustomerId() == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, bill.getCustomerId());
            }
            ps.setDouble(2, bill.getTotalAmount());
            ps.setDouble(3, bill.getGst());
            
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding bill: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public boolean addBillItem(BillItem item) {
        String sql = "INSERT INTO bill_items (bill_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getBillId());
            if (item.getProductId() == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, item.getProductId());
            }
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding bill item: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Bill getBillById(int billId) {
        String sql = "SELECT * FROM bills WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBill(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching bill by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Bill> getAllBills() {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM bills";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bills.add(mapRowToBill(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all bills: " + e.getMessage());
        }
        return bills;
    }

    @Override
    public List<Bill> getBillsByCustomerId(int customerId) {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM bills WHERE customer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bills.add(mapRowToBill(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching bills by customer ID: " + e.getMessage());
        }
        return bills;
    }

    @Override
    public List<BillItem> getBillItemsByBillId(int billId) {
        List<BillItem> items = new ArrayList<>();
        String sql = "SELECT * FROM bill_items WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToBillItem(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching bill items: " + e.getMessage());
        }
        return items;
    }

    /**
     * Maps a ResultSet row to a Bill entity.
     */
    private Bill mapRowToBill(ResultSet rs) throws SQLException {
        Integer customerId = rs.getInt("customer_id");
        if (rs.wasNull()) {
            customerId = null;
        }
        return new Bill(
                rs.getInt("bill_id"),
                customerId,
                rs.getTimestamp("bill_date"),
                rs.getDouble("total_amount"),
                rs.getDouble("gst")
        );
    }

    /**
     * Maps a ResultSet row to a BillItem entity.
     */
    private BillItem mapRowToBillItem(ResultSet rs) throws SQLException {
        Integer productId = rs.getInt("product_id");
        if (rs.wasNull()) {
            productId = null;
        }
        return new BillItem(
                rs.getInt("bill_item_id"),
                rs.getInt("bill_id"),
                productId,
                rs.getInt("quantity"),
                rs.getDouble("price")
        );
    }
}
