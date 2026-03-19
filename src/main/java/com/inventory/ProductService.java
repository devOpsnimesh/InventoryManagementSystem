package com.inventory;

public class ProductService {
    private ProductDAO productDAO = new ProductDAO();

    public void saveProduct(Product product) {
        productDAO.addProduct(product);
    }
}
