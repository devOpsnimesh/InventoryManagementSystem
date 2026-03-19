package com.toyfactory.service;

import com.toyfactory.dao.ProductDAO;
import com.toyfactory.model.Product;

import java.util.List;

public class ProductService {
    private static ProductService instance;
    private final ProductDAO productDAO;

    private ProductService() {
        this.productDAO = new ProductDAO();
    }

    public static ProductService getInstance() {
        if (instance == null) {
            instance = new ProductService();
        }
        return instance;
    }

    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    public Product addProduct(Product product) {
        return productDAO.addProduct(product);
    }

    public boolean deleteProduct(int productId) {
        return productDAO.deleteProduct(productId);
    }

    public Product getProductById(int productId) {
        return productDAO.getProductById(productId);
    }

    public Product getProductByName(String name) {
        return productDAO.getProductByName(name);
    }

    public boolean updateProduct(Product product) {
        return productDAO.updateProduct(product);
    }

    public boolean reduceStock(int productId, int quantity) {
        return productDAO.updateQuantity(productId, quantity);
    }
}
