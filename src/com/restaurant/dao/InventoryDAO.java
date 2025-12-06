package com.restaurant.dao;

import com.restaurant.model.Inventory;
import com.restaurant.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public List<Inventory> getAllInventory() throws SQLException {
        List<Inventory> items = new ArrayList<>();
        String sql = "SELECT * FROM inventory";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new Inventory(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getDouble("quantity"),
                        rs.getString("unit"),
                        rs.getDouble("threshold")));
            }
        }
        return items;
    }

    public void updateStock(int id, double quantity) throws SQLException {
        String sql = "UPDATE inventory SET quantity = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, quantity);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    public void addInventoryItem(Inventory item) throws SQLException {
        String sql = "INSERT INTO inventory (item_name, quantity, unit, threshold) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getItemName());
            pstmt.setDouble(2, item.getQuantity());
            pstmt.setString(3, item.getUnit());
            pstmt.setDouble(4, item.getThreshold());
            pstmt.executeUpdate();
        }
    }

    public void deleteInventoryItem(int id) throws SQLException {
        String sql = "DELETE FROM inventory WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}
