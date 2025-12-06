package com.restaurant.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final Properties properties = new Properties();

    static {
        try {
            // 1. Try loading from classpath
            InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties");

            // 2. If not found in classpath, try loading from src directory (dev
            // environment)
            if (input == null) {
                java.io.File srcFile = new java.io.File("src/db.properties");
                if (srcFile.exists()) {
                    input = new java.io.FileInputStream(srcFile);
                }
            }

            // 3. If still not found, try loading from current directory
            if (input == null) {
                java.io.File currentDirFile = new java.io.File("db.properties");
                if (currentDirFile.exists()) {
                    input = new java.io.FileInputStream(currentDirFile);
                }
            }

            if (input == null) {
                System.err.println("Error: db.properties not found in classpath, src/, or current directory.");
            } else {
                properties.load(input);
                input.close();
            }
        } catch (IOException ex) {
            System.err.println("Error loading db.properties: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Include the library in your classpath.");
            e.printStackTrace();
        }

        String url = properties.getProperty("db.url");
        if (url == null) {
            throw new RuntimeException("Database URL not found. Ensure db.properties is loaded correctly.");
        }

        return DriverManager.getConnection(
                url,
                properties.getProperty("db.user"),
                properties.getProperty("db.password"));
    }
}
