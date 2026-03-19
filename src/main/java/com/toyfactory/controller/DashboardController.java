package com.toyfactory.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;
import com.toyfactory.service.ProductService;
import com.toyfactory.service.SalesService;
import com.toyfactory.session.UserSession;

public class DashboardController {

    @FXML
    private Label totalProductsLabel;

    @FXML
    private Label totalSalesLabel;

    @FXML
    private Label totalRevenueLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private javafx.scene.control.Button productsButton;

    @FXML
    private javafx.scene.control.Button salesButton;

    @FXML
    private javafx.scene.control.Button notesButton;

    private ProductService productService;
    private SalesService salesService;

    public DashboardController() {
        // Initialize services in constructor
        productService = ProductService.getInstance();
        salesService = SalesService.getInstance();
        System.out.println("[DASHBOARD] Services initialized in constructor");
    }

    @FXML
    public void initialize() {
        try {
            System.out.println("[DASHBOARD] Initializing...");

            // Use Platform.runLater to ensure FXML injection is complete
            Platform.runLater(() -> {
                System.out.println("[DASHBOARD] totalProductsLabel: " + totalProductsLabel);
                System.out.println("[DASHBOARD] totalSalesLabel: " + totalSalesLabel);
                System.out.println("[DASHBOARD] totalRevenueLabel: " + totalRevenueLabel);

                // Set role label and apply role-based UI restrictions
                String role = UserSession.getInstance().getRole();
                if (roleLabel != null) {
                    roleLabel.setText("Role: " + role);
                }

                if (UserSession.getInstance().isStaff()) {
                    if (productsButton != null) productsButton.setDisable(true);
                }

                // Update UI
                updateStats();
                System.out.println("[DASHBOARD] Initialized successfully!");
            });

        } catch (Exception e) {
            System.err.println("[DASHBOARD ERROR] Initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void refreshStats() {
        System.out.println("[DASHBOARD] Stats refreshed");
        updateStats();
    }

    private void updateStats() {
        try {
            if (productService == null || salesService == null) {
                System.err.println("[DASHBOARD ERROR] Services are null!");
                return;
            }

            int totalProducts = productService.getAllProducts().size();
            int totalSales = salesService.getTotalItemsSold();
            double totalRevenue = salesService.getTotalSales();

            System.out.println("[DASHBOARD] Stats - Products: " + totalProducts + ", Sales: " + totalSales + ", Revenue: " + com.toyfactory.util.CurrencyFormatter.format(totalRevenue));

            if (totalProductsLabel != null) {
                totalProductsLabel.setText("" + totalProducts);
            } else {
                System.err.println("[DASHBOARD ERROR] totalProductsLabel is null!");
            }

            if (totalSalesLabel != null) {
                totalSalesLabel.setText("" + totalSales);
            } else {
                System.err.println("[DASHBOARD ERROR] totalSalesLabel is null!");
            }

            if (totalRevenueLabel != null) {
                totalRevenueLabel.setText(com.toyfactory.util.CurrencyFormatter.format(totalRevenue));
            } else {
                System.err.println("[DASHBOARD ERROR] totalRevenueLabel is null!");
            }

            System.out.println("[DASHBOARD] Stats updated successfully!");
        } catch (Exception e) {
            System.err.println("[DASHBOARD ERROR] Failed to update stats: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void loadProducts() {
        if (UserSession.getInstance().isStaff()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Access Denied");
            alert.setHeaderText("Insufficient Permissions");
            alert.setContentText("Staff users cannot access product management.");
            alert.showAndWait();
            return;
        }

        System.out.println("[DASHBOARD] Loading Products view...");
        loadView("/fxml/products.fxml");
    }

    @FXML
    private void loadSales() {
        System.out.println("[DASHBOARD] Loading Sales view...");
        loadView("/fxml/sales.fxml");
    }

    @FXML
    private void loadNotes() {
        System.out.println("[DASHBOARD] Loading Notes view...");
        loadView("/fxml/notes.fxml");
    }

    @FXML
    private void logout() {
        try {
            System.out.println("[DASHBOARD] Logging out...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) totalProductsLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Toy Factory Nepal - Login");
            System.out.println("[DASHBOARD] Logout successful!");
        } catch (Exception e) {
            System.err.println("[DASHBOARD ERROR] Logout failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlPath) {
        try {
            System.out.println("[DASHBOARD] Loading FXML: " + fxmlPath);
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load(), 1000, 600);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) totalProductsLabel.getScene().getWindow();
            stage.setScene(scene);
            System.out.println("[DASHBOARD] View loaded successfully: " + fxmlPath);
        } catch (Exception e) {
            System.err.println("[DASHBOARD ERROR] Failed to load view " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText("Failed to open view");
            alert.setContentText("Could not open " + fxmlPath + "\n" + e.getMessage());
            alert.showAndWait();
        }
    }
}

