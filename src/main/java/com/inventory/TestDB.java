package com.inventory;

public class TestDB {
    public static void main(String[] args) {
        // Test database connection
        DatabaseConnection.connect();

        // Create a sample product
        Product product = new Product("Toy Car", 500.0, 10);

        // Save the product using ProductService
        ProductService productService = new ProductService();
        productService.saveProduct(product);

        System.out.println("Test completed successfully");
    }
}
