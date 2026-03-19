package com.toyfactory.dao;

import com.toyfactory.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public Product addProduct(Product product) {
        String sql = "INSERT INTO product(productName, price, quantity, category) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setInt(3, product.getQuantity());
            stmt.setString(4, product.getCategory());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new IllegalStateException("Failed to insert product, no rows affected.");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }

            System.out.println("Product saved: " + product.getName());
            return product;
        } catch (Exception e) {
            System.err.println("Error saving product: " + e.getMessage());
            return null;
        }
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT productId, productName, category, price, quantity FROM product";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRow(rs));
            }
        } catch (Exception e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
        return products;
    }

    public Product getProductById(int productId) {
        String sql = "SELECT productId, productName, category, price, quantity FROM product WHERE productId = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching product by id: " + e.getMessage());
        }
        return null;
    }

    public Product getProductByName(String name) {
        String sql = "SELECT productId, productName, category, price, quantity FROM product WHERE LOWER(productName) = LOWER(?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching product by name: " + e.getMessage());
        }
        return null;
    }

    public boolean updateProduct(Product product) {
        String sql = "UPDATE product SET productName = ?, category = ?, price = ?, quantity = ? WHERE productId = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getCategory());
            stmt.setDouble(3, product.getPrice());
            stmt.setInt(4, product.getQuantity());
            stmt.setInt(5, product.getId());

            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error updating product: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM product WHERE productId = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }

    public boolean updateQuantity(int productId, int quantitySold) {
        // Ensure stock does not go negative
        String sql = "UPDATE product SET quantity = quantity - ? WHERE productId = ? AND quantity >= ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantitySold);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantitySold);

            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                System.out.println("Stock updated for productId=" + productId);
            }
            return updated;
        } catch (Exception e) {
            System.err.println("Error updating quantity: " + e.getMessage());
            return false;
        }
    }

    private Product mapRow(ResultSet rs) throws Exception {
        int id = rs.getInt("productId");
        String name = rs.getString("productName");
        String category = rs.getString("category");
        double price = rs.getDouble("price");
        int quantity = rs.getInt("quantity");
        return new Product(id, name, category, price, quantity);
    }
}
