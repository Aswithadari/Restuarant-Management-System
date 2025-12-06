package com.restaurant.model;

import java.sql.Timestamp;

public class Order {
    private int id;
    private int tableId;
    private Timestamp orderTime;
    private OrderStatus status; // PENDING, COMPLETED, CANCELLED
    private double totalAmount;

    public Order() {
    }

    public Order(int id, int tableId, Timestamp orderTime, OrderStatus status, double totalAmount) {
        this.id = id;
        this.tableId = tableId;
        this.orderTime = orderTime;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public Timestamp getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Timestamp orderTime) {
        this.orderTime = orderTime;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
