package com.restaurant.dao;

import com.restaurant.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsDAO {

    // 1. Best-Selling Dishes
    public List<Map<String, Object>> getBestSellingDishes() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT mi.name AS dish_name, mi.category, SUM(oi.quantity) AS total_quantity_sold " +
                "FROM order_items oi " +
                "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                "JOIN orders o ON oi.order_id = o.id " +
                "WHERE o.status IN ('SERVED', 'PREPARING', 'PENDING', 'COMPLETED') " +
                "GROUP BY mi.id, mi.name, mi.category " +
                "ORDER BY total_quantity_sold DESC";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("dish_name", rs.getString("dish_name"));
                row.put("category", rs.getString("category"));
                row.put("total_sold", rs.getInt("total_quantity_sold"));
                results.add(row);
            }
        }
        return results;
    }

    // 2. Daily Sales (Last 7 Days)
    public List<Map<String, Object>> getDailySales() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT DATE(bill_date) AS sale_date, SUM(total_amount) AS daily_sales, COUNT(*) AS bills_count " +
                "FROM bills " +
                "WHERE bill_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
                "GROUP BY DATE(bill_date) " +
                "ORDER BY sale_date";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("date", rs.getDate("sale_date"));
                row.put("sales", rs.getDouble("daily_sales"));
                row.put("count", rs.getInt("bills_count"));
                results.add(row);
            }
        }
        return results;
    }

    // 3. Low Stock Items
    public List<Map<String, Object>> getLowStockItems() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT item_name, quantity, unit, threshold " +
                "FROM inventory " +
                "WHERE quantity <= threshold " +
                "ORDER BY quantity ASC";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("name", rs.getString("item_name"));
                row.put("quantity", rs.getDouble("quantity"));
                row.put("unit", rs.getString("unit"));
                row.put("threshold", rs.getDouble("threshold"));
                results.add(row);
            }
        }
        return results;
    }

    // 4. Waiter Performance
    public List<Map<String, Object>> getWaiterPerformance() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT u.username AS waiter_name, COUNT(DISTINCT o.id) AS total_orders, " +
                "COALESCE(SUM(b.total_amount), 0) AS total_sales " +
                "FROM users u " +
                "LEFT JOIN orders o ON u.id = o.waiter_id " +
                "LEFT JOIN bills b ON o.id = b.order_id " +
                "WHERE u.role = 'WAITER' " +
                "GROUP BY u.id, u.username " +
                "ORDER BY total_sales DESC";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("waiter", rs.getString("waiter_name"));
                row.put("orders", rs.getInt("total_orders"));
                row.put("sales", rs.getDouble("total_sales"));
                results.add(row);
            }
        }
        return results;
    }

    // 5. Dashboard Stats (Today)
    public Map<String, Object> getDashboardStats() throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        // Total Orders Today
        String sqlOrders = "SELECT COUNT(*) FROM orders WHERE DATE(order_time) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sqlOrders)) {
            if (rs.next())
                stats.put("orders_today", rs.getInt(1));
        }

        // Total Revenue Today
        String sqlRevenue = "SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE DATE(bill_date) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sqlRevenue)) {
            if (rs.next())
                stats.put("revenue_today", rs.getDouble(1));
        }

        // Active Tables
        String sqlTables = "SELECT COUNT(*) FROM restaurant_tables WHERE status = 'OCCUPIED'";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sqlTables)) {
            if (rs.next())
                stats.put("active_tables", rs.getInt(1));
        }

        return stats;
    }
}
