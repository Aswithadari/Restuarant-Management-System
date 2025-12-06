package com.restaurant.dao;

import com.restaurant.model.Bill;
import com.restaurant.util.DBConnection;

import java.sql.*;

public class BillDAO {

    public void generateBill(int orderId, double totalAmount, double tax, double serviceCharge, String paymentMode)
            throws SQLException {
        String sql = "INSERT INTO bills (order_id, total_amount, tax_amount, service_charge, payment_mode, payment_status) VALUES (?, ?, ?, ?, ?, 'PAID') "
                +
                "ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), tax_amount=VALUES(tax_amount), service_charge=VALUES(service_charge), payment_mode=VALUES(payment_mode), payment_status='PAID'";
        String updateOrderSql = "UPDATE orders SET status='COMPLETED' WHERE id=?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, orderId);
                pstmt.setDouble(2, totalAmount);
                pstmt.setDouble(3, tax);
                pstmt.setDouble(4, serviceCharge);
                pstmt.setString(5, paymentMode);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(updateOrderSql)) {
                pstmt.setInt(1, orderId);
                pstmt.executeUpdate();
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

    public void markBillAsPaid(int orderId) throws SQLException {
        String sql = "UPDATE bills SET payment_status='PAID' WHERE order_id=?";
        String updateOrderSql = "UPDATE orders SET status='COMPLETED' WHERE id=?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, orderId);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(updateOrderSql)) {
                pstmt.setInt(1, orderId);
                pstmt.executeUpdate();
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
}
