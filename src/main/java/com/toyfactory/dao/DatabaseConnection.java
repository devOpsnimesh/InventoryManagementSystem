package com.toyfactory.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3307/inventory_db?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
        // Prevent instantiation
    }

    public static Connection connect() throws Exception {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Ensures the required tables and columns exist in the database.
     * Call this once at application startup.
     */
    public static void initializeSchema() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            // Ensure product table exists
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS product (" +
                    "productId INT AUTO_INCREMENT PRIMARY KEY, " +
                    "productName VARCHAR(255) NOT NULL, " +
                    "category VARCHAR(255) NOT NULL, " +
                    "price DOUBLE NOT NULL, " +
                    "quantity INT NOT NULL" +
                    ")");

            // Ensure `category` column exists (in case the table was created earlier without it)
            if (!columnExists(conn, "product", "category")) {
                try (Statement alter = conn.createStatement()) {
                    alter.executeUpdate("ALTER TABLE product ADD COLUMN category VARCHAR(255) NOT NULL DEFAULT ''");
                }
            }

            // Ensure sale table exists
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS sale (" +
                    "saleId INT AUTO_INCREMENT PRIMARY KEY, " +
                    "productId INT NOT NULL, " +
                    "quantity INT NOT NULL, " +
                    "date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (productId) REFERENCES product(productId)" +
                    ")");

        } catch (Exception e) {
            System.err.println("Failed to initialize database schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tableName);
            stmt.setString(2, columnName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking column existence: " + e.getMessage());
        }
        return false;
    }
}
