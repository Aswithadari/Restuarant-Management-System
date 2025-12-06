package com.restaurant.dao;

import com.restaurant.model.RestaurantTable;
import com.restaurant.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantTableDAO {

    public void addTable(RestaurantTable table) throws SQLException {
        String sql = "INSERT INTO restaurant_tables (table_number, capacity, status) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, table.getTableNumber());
            pstmt.setInt(2, table.getCapacity());
            pstmt.setString(3, table.getStatus().name());
            pstmt.executeUpdate();
        }
    }

    public List<RestaurantTable> getAllTables() throws SQLException {
        List<RestaurantTable> tables = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tables.add(new RestaurantTable(
                        rs.getInt("id"),
                        rs.getInt("table_number"),
                        rs.getInt("capacity"),
                        com.restaurant.model.TableStatus.valueOf(rs.getString("status")),
                        rs.getInt("x_pos"),
                        rs.getInt("y_pos")));
            }
        }
        return tables;
    }

    public void updateTableStatus(int tableId, com.restaurant.model.TableStatus status) throws SQLException {
        String sql = "UPDATE restaurant_tables SET status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, tableId);
            pstmt.executeUpdate();
        }
    }

    public RestaurantTable getTableById(int id) throws SQLException {
        String sql = "SELECT * FROM restaurant_tables WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new RestaurantTable(
                            rs.getInt("id"),
                            rs.getInt("table_number"),
                            rs.getInt("capacity"),
                            com.restaurant.model.TableStatus.valueOf(rs.getString("status")));
                }
            }
        }
        return null;
    }
}
