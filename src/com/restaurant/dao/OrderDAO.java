package com.restaurant.dao;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public int createOrder(int tableId) throws SQLException {
        String sql = "INSERT INTO orders (table_id, status, total_amount) VALUES (?, 'PENDING', 0.00)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, tableId);
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void addOrderItem(int orderId, int menuItemId, int quantity, double price) throws SQLException {
        double subtotal = price * quantity;
        String sqlItem = "INSERT INTO order_items (order_id, menu_item_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
        String sqlUpdateOrder = "UPDATE orders SET total_amount = total_amount + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            try (PreparedStatement pstmtItem = conn.prepareStatement(sqlItem)) {
                pstmtItem.setInt(1, orderId);
                pstmtItem.setInt(2, menuItemId);
                pstmtItem.setInt(3, quantity);
                pstmtItem.setDouble(4, subtotal);
                pstmtItem.executeUpdate();
            }

            try (PreparedStatement pstmtOrder = conn.prepareStatement(sqlUpdateOrder)) {
                pstmtOrder.setDouble(1, subtotal);
                pstmtOrder.setInt(2, orderId);
                pstmtOrder.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null)
                conn.rollback();
            throw e;
        } finally {
            if (conn != null)
                conn.setAutoCommit(true);
            if (conn != null)
                conn.close();
        }
    }

    public Order getOrderById(int id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Order(
                            rs.getInt("id"),
                            rs.getInt("table_id"),
                            rs.getTimestamp("order_time"),
                            com.restaurant.model.OrderStatus.valueOf(rs.getString("status")),
                            rs.getDouble("total_amount"));
                }
            }
        }
        return null;
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getInt("id"),
                            rs.getInt("order_id"),
                            rs.getInt("menu_item_id"),
                            rs.getInt("quantity"),
                            rs.getDouble("subtotal")));
                }
            }
        }
        return items;
    }

    public List<Order> getOrdersByStatus(com.restaurant.model.OrderStatus status) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE status=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(new Order(
                            rs.getInt("id"),
                            rs.getInt("table_id"),
                            rs.getTimestamp("order_time"),
                            com.restaurant.model.OrderStatus.valueOf(rs.getString("status")),
                            rs.getDouble("total_amount")));
                }
            }
        }
        return orders;
    }

    public void updateOrderStatus(int orderId, com.restaurant.model.OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        }
    }

    public void updateOrderTotal(int orderId, double totalAmount) throws SQLException {
        String sql = "UPDATE orders SET total_amount=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, totalAmount);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        }
    }
}
