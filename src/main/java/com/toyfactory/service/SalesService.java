package com.toyfactory.service;

import com.toyfactory.dao.SaleDAO;
import com.toyfactory.model.CartItem;
import com.toyfactory.model.Sale;

import java.util.List;

public class SalesService {
    private static SalesService instance;
    private final SaleDAO saleDAO;
    private final ProductService productService;

    private SalesService() {
        this.saleDAO = new SaleDAO();
        this.productService = ProductService.getInstance();
    }

    public static SalesService getInstance() {
        if (instance == null) {
            instance = new SalesService();
        }
        return instance;
    }

    public List<Sale> getAllSales() {
        return saleDAO.getAllSales();
    }

    public boolean processSale(List<CartItem> cartItems) {
        boolean success = true;
        for (CartItem item : cartItems) {
            boolean recorded = saleDAO.recordSale(item.getProductId(), item.getQuantity());
            boolean updatedStock = productService.reduceStock(item.getProductId(), item.getQuantity());
            if (!recorded || !updatedStock) {
                success = false;
            }
        }
        return success;
    }

    public int getTotalItemsSold() {
        return getAllSales().stream()
                .mapToInt(sale -> sale.getItems().stream().mapToInt(item -> item.getQuantity()).sum())
                .sum();
    }

    public double getTotalSales() {
        return getAllSales().stream()
                .mapToDouble(Sale::getTotalPrice)
                .sum();
    }
}
