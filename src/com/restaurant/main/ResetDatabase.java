package com.restaurant.main;

import com.restaurant.util.DatabaseInitializer;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ResetDatabase {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password);
                Statement stmt = conn.createStatement()) {

            System.out.println("Dropping database 'restaurant_db'...");
            stmt.executeUpdate("DROP DATABASE IF EXISTS restaurant_db");
            System.out.println("Database dropped.");

            System.out.println("Re-initializing database...");
            DatabaseInitializer.initialize();
            System.out.println("Database reset complete.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
