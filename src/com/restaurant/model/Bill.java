package com.restaurant.model;

import java.sql.Timestamp;

public class Bill {
    private int id;
    private int orderId;
    private Timestamp billDate;
    private double totalAmount;
    private String paymentStatus; // PAID, UNPAID

    public Bill() {}

    public Bill(int id, int orderId, Timestamp billDate, double totalAmount, String paymentStatus) {
        this.id = id;
        this.orderId = orderId;
        this.billDate = billDate;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public Timestamp getBillDate() { return billDate; }
    public void setBillDate(Timestamp billDate) { this.billDate = billDate; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
}
