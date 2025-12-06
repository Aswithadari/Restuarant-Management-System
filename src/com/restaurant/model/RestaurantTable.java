package com.restaurant.model;

public class RestaurantTable {
    private int id;
    private int tableNumber;
    private int capacity;
    private TableStatus status; // AVAILABLE, OCCUPIED
    private int x;
    private int y;

    public RestaurantTable() {
    }

    public RestaurantTable(int id, int tableNumber, int capacity, TableStatus status) {
        this(id, tableNumber, capacity, status, 0, 0);
    }

    public RestaurantTable(int id, int tableNumber, int capacity, TableStatus status, int x, int y) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = status;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    @Override
    public String toString() {
        return String.format("Table %d (Cap: %d) - %s", tableNumber, capacity, status);
    }
}
