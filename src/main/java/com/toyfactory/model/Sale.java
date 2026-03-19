package com.toyfactory.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class Sale {
    private int id;
    private List<CartItem> items;
    private double discountPercent;
    private double discountAmount;
    private LocalDateTime saleDate;

    public Sale(int id, List<CartItem> items, double discountPercent, double discountAmount, LocalDateTime saleDate) {
        this.id = id;
        this.items = items;
        this.discountPercent = discountPercent;
        this.discountAmount = discountAmount;
        this.saleDate = saleDate;
    }

    public Sale(List<CartItem> items, double discountPercent, double discountAmount) {
        this(0, items, discountPercent, discountAmount, LocalDateTime.now());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    public double getSubtotal() {
        if (items == null) return 0.0;
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalPrice() {
        double subtotal = getSubtotal();
        double discount = subtotal * (discountPercent / 100.0) + discountAmount;
        double total = subtotal - discount;
        return total < 0 ? 0 : total;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public String getProductNames() {
        if (items == null || items.isEmpty()) return "";
        return items.stream()
                .map(CartItem::getProductName)
                .collect(Collectors.joining(", "));
    }

    public String getDiscountSummary() {
        if (discountPercent <= 0 && discountAmount <= 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        if (discountPercent > 0) {
            sb.append(String.format("%.1f%%", discountPercent));
        }
        if (discountAmount > 0) {
            if (sb.length() > 0) sb.append(" + ");
            sb.append(String.format("Rs. %,.2f", discountAmount));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Sale{" +
                "id=" + id +
                ", items=" + items +
                ", discountPercent=" + discountPercent +
                ", discountAmount=" + discountAmount +
                ", saleDate=" + saleDate +
                '}';
    }
}
