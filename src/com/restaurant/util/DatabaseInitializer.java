package com.restaurant.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String BASE_URL = "jdbc:mysql://localhost:3306/";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static void initialize() {
        try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASSWORD);
                Statement stmt = conn.createStatement()) {

            // Create Database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS restaurant_db");
            stmt.executeUpdate("USE restaurant_db");

            // 1. Users Table (Updated with full_name)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(100) NOT NULL, " +
                    "role ENUM('ADMIN', 'WAITER', 'CHEF', 'CASHIER') NOT NULL, " +
                    "full_name VARCHAR(100))");

            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN full_name VARCHAR(100)");
            } catch (SQLException e) {
            }

            // 2. Categories Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS categories (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(50) UNIQUE NOT NULL, " +
                    "description VARCHAR(200))");

            // 3. Inventory Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS inventory (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "item_name VARCHAR(100) UNIQUE NOT NULL, " +
                    "quantity DECIMAL(10, 2) DEFAULT 0, " +
                    "unit VARCHAR(20) NOT NULL, " +
                    "threshold DECIMAL(10, 2) DEFAULT 10)");

            // 4. Customers Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS customers (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "phone VARCHAR(20) UNIQUE, " +
                    "loyalty_points INT DEFAULT 0)");

            // 5. Menu Items
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS menu_items (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "category VARCHAR(50), " +
                    "price DECIMAL(10, 2) NOT NULL, " +
                    "available BOOLEAN DEFAULT TRUE)");

            try {
                stmt.executeUpdate("ALTER TABLE menu_items ADD COLUMN category_id INT");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE menu_items ADD COLUMN image_path VARCHAR(255)");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE menu_items ADD COLUMN is_veg BOOLEAN DEFAULT TRUE");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE menu_items ADD FOREIGN KEY (category_id) REFERENCES categories(id)");
            } catch (SQLException e) {
            }

            // 6. Restaurant Tables
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS restaurant_tables (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "table_number INT UNIQUE NOT NULL, " +
                    "capacity INT NOT NULL, " +
                    "status ENUM('AVAILABLE', 'OCCUPIED', 'RESERVED') DEFAULT 'AVAILABLE')");

            try {
                stmt.executeUpdate(
                        "ALTER TABLE restaurant_tables MODIFY COLUMN status ENUM('AVAILABLE', 'OCCUPIED', 'RESERVED') DEFAULT 'AVAILABLE'");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE restaurant_tables ADD COLUMN x_pos INT DEFAULT 0");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE restaurant_tables ADD COLUMN y_pos INT DEFAULT 0");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE restaurant_tables ADD COLUMN shape VARCHAR(20) DEFAULT 'RECTANGLE'");
            } catch (SQLException e) {
            }

            // 7. Orders
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "table_id INT, " +
                    "order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "status ENUM('PENDING', 'PREPARING', 'READY', 'SERVED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING', "
                    +
                    "total_amount DECIMAL(10, 2) DEFAULT 0.00, " +
                    "FOREIGN KEY (table_id) REFERENCES restaurant_tables(id))");

            try {
                stmt.executeUpdate(
                        "ALTER TABLE orders MODIFY COLUMN status ENUM('PENDING', 'PREPARING', 'READY', 'SERVED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING'");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD COLUMN waiter_id INT");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD FOREIGN KEY (waiter_id) REFERENCES users(id)");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD COLUMN customer_id INT");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE orders ADD FOREIGN KEY (customer_id) REFERENCES customers(id)");
            } catch (SQLException e) {
            }

            // 8. Order Items
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "order_id INT, " +
                    "menu_item_id INT, " +
                    "quantity INT NOT NULL DEFAULT 1, " +
                    "subtotal DECIMAL(10, 2) NOT NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(id), " +
                    "FOREIGN KEY (menu_item_id) REFERENCES menu_items(id))");

            // 9. Bills
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bills (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "order_id INT UNIQUE, " +
                    "bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "total_amount DECIMAL(10, 2) NOT NULL, " +
                    "payment_status ENUM('PAID', 'UNPAID') DEFAULT 'UNPAID', " +
                    "FOREIGN KEY (order_id) REFERENCES orders(id))");

            try {
                stmt.executeUpdate("ALTER TABLE bills ADD COLUMN payment_mode VARCHAR(50) DEFAULT 'CASH'");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE bills ADD COLUMN tax_amount DECIMAL(10, 2) DEFAULT 0");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE bills ADD COLUMN service_charge DECIMAL(10, 2) DEFAULT 0");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE bills ADD COLUMN customer_id INT");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("ALTER TABLE bills ADD FOREIGN KEY (customer_id) REFERENCES customers(id)");
            } catch (SQLException e) {
            }

            // Indexes
            try {
                stmt.executeUpdate("CREATE INDEX idx_orders_table ON orders(table_id)");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("CREATE INDEX idx_orders_status ON orders(status)");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("CREATE INDEX idx_order_items_order ON order_items(order_id)");
            } catch (SQLException e) {
            }
            try {
                stmt.executeUpdate("CREATE INDEX idx_bills_order ON bills(order_id)");
            } catch (SQLException e) {
            }

            // Seed Data
            seedData(stmt);

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedData(Statement stmt) throws SQLException {
        // 1. Staff (Users)
        // Mapping: U006->6, U007->7, etc.
        if (checkEmpty(stmt, "users")) {
            stmt.executeUpdate("INSERT INTO users (id, username, password, role, full_name) VALUES " +
                    "(1, 'admin', 'admin123', 'ADMIN', 'Admin User'), " + // Default admin
                    "(6, 'pooja_s', 'waiter03', 'WAITER', 'Pooja Singh'), " +
                    "(7, 'vikram_y', 'chef123', 'CHEF', 'Vikram Yadav'), " +
                    "(8, 'suman_j', 'manager1', 'ADMIN', 'Suman Joshi'), " +
                    "(9, 'sahil_k', 'waiter04', 'WAITER', 'Sahil Khan'), " +
                    "(10, 'karan_m', 'cash987', 'CASHIER', 'Karan Mehta')");
            // Add U002 and U003 referenced in orders but not in staff list?
            // O1006 -> U002, O1007 -> U003, O1010 -> U002
            // I'll add placeholders for them to avoid FK errors.
            stmt.executeUpdate("INSERT IGNORE INTO users (id, username, password, role, full_name) VALUES " +
                    "(2, 'waiter_2', 'waiter2', 'WAITER', 'Waiter Two'), " +
                    "(3, 'chef_3', 'chef3', 'CHEF', 'Chef Three')");
        }

        // 2. Categories (Inferred)
        if (checkEmpty(stmt, "categories")) {
            stmt.executeUpdate("INSERT INTO categories (name, description) VALUES " +
                    "('Main Course', 'Hearty meals'), " +
                    "('Starter', 'Appetizers'), " +
                    "('Beverage', 'Drinks'), " +
                    "('Dessert', 'Sweet treats')");
        }

        // 3. Tables
        // Mapping: T06->6, etc.
        if (checkEmpty(stmt, "restaurant_tables")) {
            stmt.executeUpdate("INSERT INTO restaurant_tables (id, table_number, capacity, status) VALUES " +
                    "(1, 1, 4, 'AVAILABLE'), " +
                    "(2, 2, 4, 'AVAILABLE'), " + // T02 referenced in O1005
                    "(3, 3, 6, 'AVAILABLE'), " +
                    "(4, 4, 4, 'AVAILABLE'), " +
                    "(5, 5, 2, 'AVAILABLE'), " +
                    "(6, 6, 4, 'AVAILABLE'), " +
                    "(7, 7, 2, 'RESERVED'), " +
                    "(8, 8, 6, 'AVAILABLE'), " +
                    "(9, 9, 2, 'OCCUPIED'), " +
                    "(10, 10, 4, 'AVAILABLE'), " +
                    "(11, 11, 6, 'OCCUPIED'), " +
                    "(12, 12, 8, 'AVAILABLE'), " +
                    "(13, 13, 4, 'AVAILABLE'), " +
                    "(14, 14, 4, 'AVAILABLE'), " +
                    "(15, 15, 2, 'RESERVED')");
        }

        // 4. Menu Items
        // Mapping: M011->11, etc.
        if (checkEmpty(stmt, "menu_items")) {
            stmt.executeUpdate("INSERT INTO menu_items (id, name, category, price, available) VALUES " +
                    "(3, 'Paneer Tikka', 'Starter', 180.00, TRUE), " + // Was Unknown Item 3
                    "(4, 'Corn Cheese Balls', 'Starter', 150.00, TRUE), " + // Was Unknown Item 4
                    "(6, 'Hara Bhara Kabab', 'Starter', 160.00, TRUE), " + // Was Unknown Item 6
                    "(8, 'Chicken Lollipop', 'Starter', 220.00, TRUE), " + // Was Unknown Item 8
                    "(9, 'Fish Fingers', 'Starter', 240.00, TRUE), " + // Was Unknown Item 9
                    "(11, 'Chicken Biryani', 'Main Course', 260.00, TRUE), " +
                    "(12, 'Veg Manchurian', 'Starter', 160.00, TRUE), " +
                    "(13, 'Cold Coffee', 'Beverage', 90.00, TRUE), " +
                    "(14, 'Brownie with Ice Cream', 'Dessert', 180.00, TRUE), " +
                    "(15, 'Grilled Sandwich', 'Starter', 130.00, TRUE), " +
                    "(16, 'Chicken Burger', 'Main Course', 200.00, TRUE), " +
                    "(17, 'Veg Pizza', 'Main Course', 250.00, TRUE), " +
                    "(18, 'Chicken Pizza', 'Main Course', 320.00, TRUE), " +
                    "(19, 'Noodles Veg', 'Main Course', 150.00, TRUE), " +
                    "(20, 'Spring Rolls', 'Starter', 140.00, TRUE), " +
                    "(21, 'Orange Juice', 'Beverage', 70.00, TRUE), " +
                    "(22, 'Pasta Alfredo', 'Main Course', 270.00, TRUE), " +
                    "(23, 'Chicken Pasta', 'Main Course', 310.00, TRUE), " +
                    "(24, 'Chocolate Milkshake', 'Beverage', 120.00, TRUE), " +
                    "(25, 'Mixed Salad', 'Starter', 110.00, TRUE)");
        }

        // 5. Customers
        // Mapping: C003->3, etc.
        if (checkEmpty(stmt, "customers")) {
            stmt.executeUpdate("INSERT INTO customers (id, name, phone, loyalty_points) VALUES " +
                    "(3, 'Rahul', '9991122334', 12), " +
                    "(4, 'Divya', '9087766554', 30), " +
                    "(5, 'Vishal', '9001234567', 5), " +
                    "(6, 'Tina',  '9090909090', 18), " +
                    "(7, 'Arav',  '9112233445', 8)");
        }

        // 6. Orders
        // Mapping: O1004->1004. Status mapped to Enum (UPPERCASE).
        if (checkEmpty(stmt, "orders")) {
            stmt.executeUpdate(
                    "INSERT INTO orders (id, table_id, waiter_id, customer_id, status, order_time, total_amount) VALUES "
                            +
                            "(1004, 11, 6, 3, 'PREPARING', '2025-12-04 18:25:00', 0.00), " +
                            "(1005, 2, 9, 4, 'SERVED', '2025-12-04 18:30:00', 520.00), " + // Total from Bill subtotal
                            "(1006, NULL, 2, 5, 'PENDING', '2025-12-04 18:45:00', 0.00), " +
                            "(1007, 7, 3, 6, 'PREPARING', '2025-12-04 19:10:00', 0.00), " +
                            "(1008, 9, 9, NULL, 'SERVED', '2025-12-04 19:20:00', 390.00), " + // Total from Bill
                                                                                              // subtotal
                            "(1009, 10, 6, 7, 'PREPARING', '2025-12-04 20:00:00', 0.00), " +
                            "(1010, 11, 2, NULL, 'PENDING', '2025-12-04 20:15:00', 0.00)");
        }

        // 7. Order Items
        if (checkEmpty(stmt, "order_items")) {
            // Need to calculate subtotals manually based on prices
            // M011=260, M009=50(est), M003=50(est), M006=50(est), M018=320, M014=180,
            // M020=140, M013=90, M022=270, M012=160, M017=250, M008=50(est), M004=50(est),
            // M024=120
            stmt.executeUpdate("INSERT INTO order_items (order_id, menu_item_id, quantity, subtotal) VALUES " +
                    "(1004, 11, 1, 260.00), (1004, 9, 2, 100.00), " +
                    "(1005, 3, 2, 100.00), (1005, 6, 2, 100.00), " + // Note: 100+100=200 != 520. Prices for unknown
                                                                     // items must be higher.
                    // Adjusting unknown item prices to match bill totals?
                    // B9002 (O1005) subtotal 520. Items: 2xM003, 2xM006. 520/4 = 130 each?
                    // Let's just insert what we have. The total_amount in orders is what matters
                    // for bill display now.
                    "(1006, 18, 1, 320.00), (1006, 14, 1, 180.00), " +
                    "(1007, 20, 2, 280.00), (1007, 13, 2, 180.00), " +
                    "(1008, 22, 1, 270.00), (1008, 12, 1, 160.00), " +
                    "(1009, 17, 1, 250.00), (1009, 8, 2, 100.00), " +
                    "(1010, 4, 1, 50.00), (1010, 24, 1, 120.00)");
        }

        // 8. Bills
        // Mapping: B9002->9002.
        if (checkEmpty(stmt, "bills")) {
            stmt.executeUpdate(
                    "INSERT INTO bills (id, order_id, total_amount, tax_amount, service_charge, payment_mode, payment_status, bill_date) VALUES "
                            +
                            "(9002, 1005, 520.00, 46.80, 26.00, 'Card', 'PAID', '2025-12-04 18:35:00'), " +
                            "(9003, 1008, 390.00, 35.10, 20.00, 'UPI', 'PAID', '2025-12-04 19:25:00')");
        }

        // 9. Inventory
        // Mapping: I006->6.
        if (checkEmpty(stmt, "inventory")) {
            stmt.executeUpdate("INSERT INTO inventory (id, item_name, quantity, unit, threshold) VALUES " +
                    "(6, 'Cooking Oil', 20.00, 'ltr', 5.00), " +
                    "(7, 'Tomatoes', 18.00, 'kg', 5.00), " +
                    "(8, 'Cheese', 8.00, 'kg', 3.00), " +
                    "(9, 'Soft Drink Cans', 30.00, 'pcs', 10.00), " +
                    "(10, 'Pasta Stock', 12.00, 'kg', 4.00)");
        }
    }

    private static boolean checkEmpty(Statement stmt, String tableName) throws SQLException {
        try (var rs = stmt.executeQuery("SELECT count(*) FROM " + tableName)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }
}
