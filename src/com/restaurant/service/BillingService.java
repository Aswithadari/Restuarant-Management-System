package com.restaurant.service;

import com.restaurant.dao.BillDAO;
import com.restaurant.dao.OrderDAO;
import com.restaurant.dao.RestaurantTableDAO;
import com.restaurant.model.Order;
import com.restaurant.model.TableStatus;

import java.sql.SQLException;

public class BillingService {
    private final BillDAO billDAO = new BillDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final RestaurantTableDAO tableDAO = new RestaurantTableDAO();

    public void generateBill(int orderId) throws SQLException {
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        // Recalculate total from items to ensure accuracy (fixes zero total in seed
        // data)
        java.util.List<com.restaurant.model.OrderItem> items = orderDAO.getOrderItems(orderId);
        double totalAmount = 0;
        for (com.restaurant.model.OrderItem item : items) {
            totalAmount += item.getSubtotal();
        }

        // Update order total in database to ensure consistency
        orderDAO.updateOrderTotal(orderId, totalAmount);

        // Calculate tax and service charge (e.g., 5% tax)
        double tax = totalAmount * 0.05;
        double serviceCharge = 0; // Can be added if needed
        billDAO.generateBill(orderId, totalAmount, tax, serviceCharge, "CASH");
    }

    public void processPayment(int orderId) throws SQLException {
        billDAO.markBillAsPaid(orderId);
        Order order = orderDAO.getOrderById(orderId);
        if (order != null) {
            tableDAO.updateTableStatus(order.getTableId(), TableStatus.AVAILABLE);
        }
    }
}
