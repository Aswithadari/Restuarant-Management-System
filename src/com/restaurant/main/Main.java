package com.restaurant.main;

import com.restaurant.dao.*;
import com.restaurant.model.*;
import com.restaurant.service.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private static final RestaurantTableDAO tableDAO = new RestaurantTableDAO();
    private static final OrderDAO orderDAO = new OrderDAO();

    private static final UserDAO userDAO = new UserDAO();
    private static final InventoryDAO inventoryDAO = new InventoryDAO();
    private static final AnalyticsDAO analyticsDAO = new AnalyticsDAO();
    private static final OrderService orderService = new OrderService();
    private static final BillingService billingService = new BillingService();

    private static User currentUser;

    public static void main(String[] args) {
        // Initialize Database
        com.restaurant.util.DatabaseInitializer.initialize();
        com.restaurant.util.LoggerHelper.logInfo("Application Started");

        System.out.println("Welcome to Restaurant Management System");

        // Login Loop
        while (currentUser == null) {
            login();
        }

        // Main Menu Loop
        while (true) {
            UserRole role = currentUser.getRole();
            System.out.println("\n=== Main Menu (" + role + ") ===");
            System.out.println("0. Dashboard");

            if (role == UserRole.ADMIN) {
                System.out.println("1. Manage Menu");
                System.out.println("2. Manage Tables");
            }
            if (role == UserRole.ADMIN || role == UserRole.WAITER) {
                System.out.println("3. Take Order");
            }
            if (role == UserRole.ADMIN || role == UserRole.WAITER || role == UserRole.CHEF) {
                System.out.println("4. Kitchen View (KDS)");
            }
            if (role == UserRole.ADMIN || role == UserRole.WAITER || role == UserRole.CASHIER) {
                System.out.println("5. Generate Bill");
            }
            if (role == UserRole.ADMIN || role == UserRole.CHEF) {
                System.out.println("6. Manage Inventory");
            }
            if (role == UserRole.ADMIN || role == UserRole.WAITER || role == UserRole.CASHIER) {
                System.out.println("7. View Reports");
            }
            System.out.println("8. Logout");
            System.out.println("9. Exit");

            int choice = -1;
            try {
                String input = scanner.nextLine();
                if (input.isEmpty())
                    continue;
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
                continue;
            }

            boolean allowed = false;
            switch (choice) {
                case 0:
                    allowed = true;
                    break;
                case 1:
                    allowed = (role == UserRole.ADMIN);
                    break;
                case 2:
                    allowed = (role == UserRole.ADMIN);
                    break;
                case 3:
                    allowed = (role == UserRole.ADMIN || role == UserRole.WAITER);
                    break;
                case 4:
                    allowed = (role == UserRole.ADMIN || role == UserRole.WAITER || role == UserRole.CHEF);
                    break;
                case 5:
                    allowed = (role == UserRole.ADMIN || role == UserRole.WAITER || role == UserRole.CASHIER);
                    break;
                case 6:
                    allowed = (role == UserRole.ADMIN || role == UserRole.CHEF);
                    break;
                case 7:
                    allowed = (role == UserRole.ADMIN || role == UserRole.WAITER || role == UserRole.CASHIER);
                    break;
                case 8:
                case 9:
                    allowed = true;
                    break;
                default:
                    allowed = false;
            }

            if (!allowed) {
                System.out.println("Access Denied or Invalid Option.");
                continue;
            }

            try {
                switch (choice) {
                    case 0:
                        showDashboard();
                        break;
                    case 1:
                        manageMenu();
                        break;
                    case 2:
                        manageTables();
                        break;
                    case 3:
                        takeOrder();
                        break;
                    case 4:
                        kitchenView();
                        break;
                    case 5:
                        generateBill();
                        break;
                    case 6:
                        manageInventory();
                        break;
                    case 7:
                        viewReports();
                        break;
                    case 8:
                        currentUser = null;
                        System.out.println("Logged out.");
                        while (currentUser == null)
                            login();
                        break;
                    case 9:
                        System.out.println("Exiting...");
                        return;
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private static void login() {
        System.out.println("\n--- Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            User user = userDAO.validateUser(username, password);
            if (user != null) {
                currentUser = user;
                System.out.println("Login Successful! Welcome " + user.getUsername());
            } else {
                System.out.println("Invalid credentials. Try again.");
            }
        } catch (SQLException e) {
            System.err.println("Login Error: " + e.getMessage());
        }
    }

    private static void manageMenu() throws SQLException {
        System.out.println("\n--- Manage Menu ---");
        System.out.println("1. View All Items");
        System.out.println("2. Add Item");
        System.out.println("3. Update Item");
        System.out.println("4. Delete Item");
        int choice = com.restaurant.util.InputHelper.readInt(scanner, "Enter choice: ");

        switch (choice) {
            case 1:
                List<MenuItem> items = menuItemDAO.getAllMenuItems();
                System.out.printf("%-5s %-20s %-15s %-10s %-10s%n", "ID", "Name", "Category", "Price", "Avail");
                System.out.println("---------------------------------------------------------------");
                for (MenuItem item : items) {
                    System.out.printf("%-5d %-20s %-15s $%-9.2f %-10s%n",
                            item.getId(), item.getName(), item.getCategory(), item.getPrice(), item.isAvailable());
                }
                break;
            case 2:
                String name = com.restaurant.util.InputHelper.readNonEmptyString(scanner, "Enter Name: ");
                String category = com.restaurant.util.InputHelper.readNonEmptyString(scanner, "Enter Category: ");
                double price = com.restaurant.util.InputHelper.readDouble(scanner, "Enter Price: ");
                menuItemDAO.addMenuItem(new MenuItem(name, category, price, true));
                System.out.println("Item added!");
                break;
            case 3:
                int id = com.restaurant.util.InputHelper.readInt(scanner, "Enter ID to update: ");
                MenuItem item = menuItemDAO.getMenuItemById(id);
                if (item != null) {
                    System.out.print("Enter New Name (" + item.getName() + "): ");
                    String newName = scanner.nextLine();
                    if (!newName.isEmpty())
                        item.setName(newName);

                    System.out.print("Enter New Price (" + item.getPrice() + "): ");
                    String newPrice = scanner.nextLine();
                    if (!newPrice.isEmpty())
                        item.setPrice(Double.parseDouble(newPrice));

                    menuItemDAO.updateMenuItem(item);
                    System.out.println("Item updated!");
                } else {
                    System.out.println("Item not found.");
                }
                break;
            case 4:
                int delId = com.restaurant.util.InputHelper.readInt(scanner, "Enter ID to delete: ");
                menuItemDAO.deleteMenuItem(delId);
                System.out.println("Item deleted!");
                break;
        }
    }

    private static void manageTables() throws SQLException {
        System.out.println("\n--- Manage Tables ---");
        System.out.println("1. View All Tables");
        System.out.println("2. Add Table");
        System.out.println("3. Update Table Status");
        int choice = com.restaurant.util.InputHelper.readInt(scanner, "Enter choice: ");

        switch (choice) {
            case 1:
                List<RestaurantTable> tables = tableDAO.getAllTables();
                System.out.printf("%-5s %-10s %-10s %-10s%n", "ID", "Table #", "Capacity", "Status");
                System.out.println("----------------------------------------");
                for (RestaurantTable t : tables) {
                    System.out.printf("%-5d %-10d %-10d %-10s%n", t.getId(), t.getTableNumber(), t.getCapacity(),
                            t.getStatus());
                }
                break;
            case 2:
                int num = com.restaurant.util.InputHelper.readInt(scanner, "Enter Table Number: ");
                int cap = com.restaurant.util.InputHelper.readInt(scanner, "Enter Capacity: ");
                tableDAO.addTable(new RestaurantTable(0, num, cap, com.restaurant.model.TableStatus.AVAILABLE));
                System.out.println("Table added!");
                break;
            case 3:
                int id = com.restaurant.util.InputHelper.readInt(scanner, "Enter Table ID: ");
                System.out.print("Enter New Status (AVAILABLE/RESERVED/OCCUPIED): ");
                String statusStr = scanner.nextLine().toUpperCase();
                try {
                    com.restaurant.model.TableStatus status = com.restaurant.model.TableStatus.valueOf(statusStr);
                    tableDAO.updateTableStatus(id, status);
                    System.out.println("Table status updated!");
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid status. Use AVAILABLE, RESERVED, or OCCUPIED.");
                }
                break;
        }
    }

    private static void takeOrder() {
        System.out.println("\n--- Take Order ---");
        int tableId = com.restaurant.util.InputHelper.readInt(scanner, "Enter Table ID: ");

        try {
            int orderId = orderService.createOrder(tableId);
            if (orderId == -1) {
                System.out.println("Failed to create order.");
                return;
            }
            System.out.println("Order created with ID: " + orderId);

            while (true) {
                int itemId = com.restaurant.util.InputHelper.readInt(scanner,
                        "Enter Menu Item ID to add (or 0 to finish): ");
                if (itemId == 0)
                    break;

                int qty = com.restaurant.util.InputHelper.readInt(scanner, "Enter Quantity: ");
                try {
                    orderService.addItemToOrder(orderId, itemId, qty);
                    System.out.println("Item added.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
            orderService.sendToKitchen(orderId);
            System.out.println("Order sent to kitchen (Status: PREPARING).");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void kitchenView() throws SQLException {
        System.out.println("\n--- Kitchen Display System (KDS) ---");
        List<Order> orders = orderDAO.getOrdersByStatus(com.restaurant.model.OrderStatus.PREPARING);
        if (orders.isEmpty()) {
            System.out.println("No orders pending preparation.");
        } else {
            for (Order o : orders) {
                System.out.println("Order #" + o.getId() + " (Table " + o.getTableId() + ") - " + o.getStatus());
                List<OrderItem> items = orderDAO.getOrderItems(o.getId());
                for (OrderItem item : items) {
                    MenuItem mi = menuItemDAO.getMenuItemById(item.getMenuItemId());
                    System.out.println("  - " + mi.getName() + " x" + item.getQuantity());
                }
                System.out.println("-----------------------------");
            }
            int oid = com.restaurant.util.InputHelper.readInt(scanner,
                    "Enter Order ID to mark as SERVED (or 0 to skip): ");
            if (oid != 0) {
                orderService.markServed(oid);
                System.out.println("Order marked as SERVED.");
            }
        }
    }

    private static void generateBill() {
        System.out.println("\n--- Generate Bill ---");
        int orderId = com.restaurant.util.InputHelper.readInt(scanner, "Enter Order ID: ");

        try {
            billingService.generateBill(orderId);
            System.out.println("Bill generated.");

            // Show bill details
            System.out.println("\n--- Bill Details ---");
            System.out.printf("%-20s %-10s %-10s %-10s%n", "Item", "Qty", "Price", "Subtotal");
            System.out.println("-------------------------------------------------------");

            List<OrderItem> items = orderDAO.getOrderItems(orderId);
            for (OrderItem item : items) {
                MenuItem mi = menuItemDAO.getMenuItemById(item.getMenuItemId());
                System.out.printf("%-20s %-10d $%-9.2f $%-9.2f%n",
                        mi.getName(), item.getQuantity(), mi.getPrice(), item.getSubtotal());
            }
            System.out.println("-------------------------------------------------------");

            // Re-fetching to show total
            Order order = orderDAO.getOrderById(orderId);
            System.out.printf("Total Amount to Pay: $%.2f%n", order.getTotalAmount());

            System.out.print("Mark as Paid? (y/n): ");
            if (scanner.nextLine().equalsIgnoreCase("y")) {
                billingService.processPayment(orderId);
                System.out.println("Bill paid and table freed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void manageInventory() throws SQLException {
        System.out.println("\n--- Manage Inventory ---");
        System.out.println("1. View Inventory");
        System.out.println("2. Add Item");
        System.out.println("3. Update Stock");
        int choice = com.restaurant.util.InputHelper.readInt(scanner, "Enter choice: ");

        switch (choice) {
            case 1:
                List<Inventory> items = inventoryDAO.getAllInventory();
                System.out.printf("%-5s %-20s %-10s %-10s %-10s%n", "ID", "Name", "Qty", "Unit", "Threshold");
                System.out.println("----------------------------------------------------------");
                for (Inventory i : items) {
                    System.out.printf("%-5d %-20s %-10.2f %-10s %-10.2f%n",
                            i.getId(), i.getItemName(), i.getQuantity(), i.getUnit(), i.getThreshold());
                }
                break;
            case 2:
                String name = com.restaurant.util.InputHelper.readNonEmptyString(scanner, "Item Name: ");
                double qty = com.restaurant.util.InputHelper.readDouble(scanner, "Quantity: ");
                String unit = com.restaurant.util.InputHelper.readNonEmptyString(scanner, "Unit: ");
                double th = com.restaurant.util.InputHelper.readDouble(scanner, "Threshold: ");
                inventoryDAO.addInventoryItem(new Inventory(0, name, qty, unit, th));
                System.out.println("Item added!");
                break;
            case 3:
                int id = com.restaurant.util.InputHelper.readInt(scanner, "Enter ID: ");
                double newQty = com.restaurant.util.InputHelper.readDouble(scanner, "New Quantity: ");
                inventoryDAO.updateStock(id, newQty);
                System.out.println("Stock updated!");
                break;
        }
    }

    private static void viewReports() throws SQLException {
        System.out.println("\n--- Analytics & Reports ---");
        System.out.println("1. Best Selling Dishes");
        System.out.println("2. Daily Sales (Last 7 Days)");
        System.out.println("3. Low Stock Alerts");
        System.out.println("4. Waiter Performance");
        System.out.println("5. Export Best Selling to CSV");
        int choice = com.restaurant.util.InputHelper.readInt(scanner, "Enter choice: ");

        switch (choice) {
            case 1:
                List<Map<String, Object>> bestSelling = analyticsDAO.getBestSellingDishes();
                System.out.printf("%-20s %-15s %-10s%n", "Dish", "Category", "Sold");
                bestSelling.forEach(r -> System.out.printf("%-20s %-15s %-10d%n", r.get("dish_name"), r.get("category"),
                        r.get("total_sold")));
                break;
            case 2:
                List<Map<String, Object>> sales = analyticsDAO.getDailySales();
                System.out.printf("%-15s %-15s %-10s%n", "Date", "Sales", "Bills");
                sales.forEach(r -> System.out.printf("%-15s $%-14.2f %-10d%n", r.get("date"), r.get("sales"),
                        r.get("count")));
                break;
            case 3:
                List<Map<String, Object>> lowStock = analyticsDAO.getLowStockItems();
                System.out.printf("%-20s %-10s %-10s %-10s%n", "Item", "Qty", "Unit", "Threshold");
                lowStock.forEach(r -> System.out.printf("%-20s %-10.2f %-10s %-10.2f%n", r.get("name"),
                        r.get("quantity"), r.get("unit"), r.get("threshold")));
                break;
            case 4:
                List<Map<String, Object>> waiters = analyticsDAO.getWaiterPerformance();
                System.out.printf("%-15s %-10s %-15s%n", "Waiter", "Orders", "Sales");
                waiters.forEach(r -> System.out.printf("%-15s %-10d $%-14.2f%n", r.get("waiter"), r.get("orders"),
                        r.get("sales")));
                break;
            case 5:
                List<Map<String, Object>> data = analyticsDAO.getBestSellingDishes();
                com.restaurant.util.ReportExporter.exportToCSV("best_selling.csv", data,
                        new String[] { "Dish Name", "Category", "Total Sold" },
                        new String[] { "dish_name", "category", "total_sold" });
                break;
        }
    }

    private static void showDashboard() throws SQLException {
        System.out.println("\n--- Today's Dashboard ---");
        Map<String, Object> stats = analyticsDAO.getDashboardStats();
        System.out.println("Total Orders Today: " + stats.getOrDefault("orders_today", 0));
        System.out.printf("Total Revenue Today: $%.2f%n", stats.getOrDefault("revenue_today", 0.0));
        System.out.println("Active Tables: " + stats.getOrDefault("active_tables", 0));

        // Top 3 Dishes Today (reusing best selling logic but maybe filtering for today?
        // The existing getBestSellingDishes is overall.
        // For now, let's show overall best selling as 'Trending Dishes')
        System.out.println("\n--- Trending Dishes ---");
        List<Map<String, Object>> bestSelling = analyticsDAO.getBestSellingDishes();
        bestSelling.stream().limit(3).forEach(r -> System.out.printf("- %s (%s): %d sold%n", r.get("dish_name"),
                r.get("category"), r.get("total_sold")));
    }
}
