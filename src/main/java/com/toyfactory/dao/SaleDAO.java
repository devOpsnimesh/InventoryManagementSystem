package com.toyfactory.dao;

import com.toyfactory.model.CartItem;
import com.toyfactory.model.Sale;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    public boolean recordSale(int productId, int quantity) {
        String sql = "INSERT INTO sale(productId, quantity) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setInt(2, quantity);

            int affected = stmt.executeUpdate();
            boolean success = affected > 0;
            if (success) {
                System.out.println("Sale saved for productId=" + productId + " quantity=" + quantity);
            }
            return success;
        } catch (Exception e) {
            System.err.println("Error saving sale: " + e.getMessage());
            return false;
        }
    }

    public List<Sale> getAllSales() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT s.saleId, s.productId, s.quantity, s.date, p.productName, p.price " +
                "FROM sale s " +
                "JOIN product p ON s.productId = p.productId " +
                "ORDER BY s.date DESC";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int saleId = rs.getInt("saleId");
                int productId = rs.getInt("productId");
                int quantity = rs.getInt("quantity");
                String productName = rs.getString("productName");
                double price = rs.getDouble("price");
                Timestamp ts = rs.getTimestamp("date");
                LocalDateTime date = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

                CartItem item = new CartItem(productId, productName, quantity, price);
                Sale sale = new Sale(saleId, List.of(item), 0.0, 0.0, date);
                sales.add(sale);
            }
        } catch (Exception e) {
            System.err.println("Error loading sales: " + e.getMessage());
        }

        return sales;
    }
}
