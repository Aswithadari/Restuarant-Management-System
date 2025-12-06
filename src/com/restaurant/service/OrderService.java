package com.restaurant.service;

import com.restaurant.dao.OrderDAO;
import com.restaurant.dao.RestaurantTableDAO;
import com.restaurant.dao.MenuItemDAO;
import com.restaurant.model.MenuItem;
import com.restaurant.model.OrderStatus;
import com.restaurant.model.TableStatus;

import java.sql.SQLException;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final RestaurantTableDAO tableDAO = new RestaurantTableDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    public int createOrder(int tableId) throws SQLException {
        if (tableDAO.getTableById(tableId) == null) {
            throw new IllegalArgumentException("Table with ID " + tableId + " not found.");
        }

        // Check if table is available (optional, but good practice)
        // For now, we just create the order and mark table occupied
        int orderId = orderDAO.createOrder(tableId);
        if (orderId != -1) {
            tableDAO.updateTableStatus(tableId, TableStatus.OCCUPIED);
        }
        return orderId;
    }

    public void addItemToOrder(int orderId, int menuItemId, int quantity) throws SQLException {
        MenuItem item = menuItemDAO.getMenuItemById(menuItemId);
        if (item != null) {
            orderDAO.addOrderItem(orderId, menuItemId, quantity, item.getPrice());
        } else {
            throw new IllegalArgumentException("Invalid Menu Item ID");
        }
    }

    public void sendToKitchen(int orderId) throws SQLException {
        orderDAO.updateOrderStatus(orderId, OrderStatus.PREPARING);
    }

    public void markServed(int orderId) throws SQLException {
        orderDAO.updateOrderStatus(orderId, OrderStatus.SERVED);
    }
}
