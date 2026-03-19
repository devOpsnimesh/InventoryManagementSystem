package com.toyfactory.controller;

import com.toyfactory.model.CartItem;
import com.toyfactory.model.Product;
import com.toyfactory.model.Sale;
import com.toyfactory.service.ProductService;
import com.toyfactory.service.SalesService;
import com.toyfactory.util.CurrencyFormatter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SalesController {

    @FXML
    private ComboBox<Product> itemCombo;

    @FXML
    private TextField unitPriceField;

    @FXML
    private TextField quantityField;

    @FXML
    private TableView<CartItem> cartTable;

    @FXML
    private TableColumn<CartItem, String> cartProductColumn;

    @FXML
    private TableColumn<CartItem, Integer> cartQuantityColumn;

    @FXML
    private TableColumn<CartItem, Double> cartUnitPriceColumn;

    @FXML
    private TableColumn<CartItem, Double> cartSubtotalColumn;

    @FXML
    private Button removeCartItemButton;

    @FXML
    private TextField discountPercentField;

    @FXML
    private TextField discountRupeesField;

    @FXML
    private Label totalLabel;

    @FXML
    private TableView<Sale> salesTable;

    @FXML
    private TableColumn<Sale, Integer> saleIdColumn;

    @FXML
    private TableColumn<Sale, Integer> saleItemCountColumn;

    @FXML
    private TableColumn<Sale, String> saleProductsColumn;

    @FXML
    private TableColumn<Sale, Double> saleTotalColumn;

    @FXML
    private TableColumn<Sale, String> saleDiscountColumn;

    @FXML
    private TableColumn<Sale, String> saleDateColumn;

    @FXML
    private TableColumn<Sale, String> saleDetailsColumn;

    private final ProductService productService = ProductService.getInstance();
    private final SalesService salesService = SalesService.getInstance();

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupCartTableColumns();
        setupSalesTableColumns();
        populateProductCombo();
        loadSalesHistory();
        updateTotal();
    }

    private void populateProductCombo() {
        ObservableList<Product> products = FXCollections.observableArrayList(productService.getAllProducts());
        itemCombo.setItems(products);

        itemCombo.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Product product) {
                return product != null ? product.getName() : "";
            }

            @Override
            public Product fromString(String string) {
                if (string == null) return null;
                return products.stream()
                        .filter(p -> p.getName().equalsIgnoreCase(string.trim()))
                        .findFirst()
                        .orElse(null);
            }
        });

        itemCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                unitPriceField.setText(String.valueOf(newVal.getPrice()));
            }
        });
    }

    private void setupCartTableColumns() {
        cartProductColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProductName()));
        cartQuantityColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getQuantity()).asObject());
        cartUnitPriceColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getUnitPrice()).asObject());
        cartSubtotalColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getSubtotal()).asObject());

        cartUnitPriceColumn.setCellFactory(column -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(CurrencyFormatter.format(price));
                }
            }
        });

        cartSubtotalColumn.setCellFactory(column -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                } else {
                    setText(CurrencyFormatter.format(value));
                }
            }
        });

        cartTable.setItems(cartItems);
    }

    private void setupSalesTableColumns() {
        saleIdColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        saleItemCountColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getItemCount()).asObject());

        saleProductsColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProductNames()));

        saleTotalColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getTotalPrice()).asObject());
        saleTotalColumn.setCellFactory(column -> new TableCell<Sale, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                } else {
                    setText(CurrencyFormatter.format(value));
                }
            }
        });

        saleDiscountColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDiscountSummary()));

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        saleDateColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getSaleDate().format(dateFormatter)));

        saleDetailsColumn.setCellFactory(column -> new TableCell<Sale, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Button detailsButton = new Button("View");
                    detailsButton.setOnAction(event -> showSaleDetails(getTableView().getItems().get(getIndex())));
                    setGraphic(detailsButton);
                }
            }
        });
    }

    private void loadSalesHistory() {
        ObservableList<Sale> sales = FXCollections.observableArrayList(salesService.getAllSales());
        salesTable.setItems(sales);
    }

    @FXML
    private void addToCart() {
        try {
            Product selectedProduct = itemCombo.getValue();
            Product product = selectedProduct;
            if (product == null) {
                String typed = itemCombo.getEditor().getText();
                product = productService.getProductByName(typed);
            }

            if (product == null) {
                showAlert("Warning", "Select a valid product from the list");
                return;
            }

            double unitPrice = product.getPrice();
            if (unitPrice <= 0) {
                showAlert("Error", "Product has invalid price");
                return;
            }

            int quantity = Integer.parseInt(quantityField.getText());
            if (quantity <= 0) {
                showAlert("Error", "Quantity must be greater than 0");
                return;
            }

            final int productId = product.getId();
            final String productName = product.getName();

            // If already in cart, increase quantity
            CartItem existing = cartItems.stream()
                    .filter(item -> item.getProductId() == productId)
                    .findFirst()
                    .orElse(null);

            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + quantity);
                cartTable.refresh();
            } else {
                cartItems.add(new CartItem(productId, productName, quantity, unitPrice));
            }

            itemCombo.getSelectionModel().clearSelection();
            itemCombo.getEditor().clear();
            unitPriceField.clear();
            quantityField.clear();
            updateTotal();
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid number format");
        }
    }

    @FXML
    private void removeCartItem() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cartItems.remove(selected);
            updateTotal();
        } else {
            showAlert("Warning", "Select an item to remove");
        }
    }

    @FXML
    private void completeSale() {
        if (cartItems.isEmpty()) {
            showAlert("Warning", "Cart is empty. Add products before completing a sale.");
            return;
        }

        boolean success = salesService.processSale(new ArrayList<>(cartItems));
        if (!success) {
            showAlert("Error", "Failed to complete sale. Check logs for details.");
            return;
        }

        cartItems.clear();
        itemCombo.getSelectionModel().clearSelection();
        itemCombo.getEditor().clear();
        unitPriceField.clear();
        quantityField.clear();
        discountPercentField.clear();
        discountRupeesField.clear();

        loadSalesHistory();
        updateTotal();

        showAlert("Success", "Sale completed successfully");
    }

    private void updateTotal() {
        double subtotal = cartItems.stream().mapToDouble(CartItem::getSubtotal).sum();
        double discountPercent = parseDoubleOrZero(discountPercentField.getText());
        double discountRupees = parseDoubleOrZero(discountRupeesField.getText());

        double discountValue = subtotal * (discountPercent / 100.0) + discountRupees;
        double total = subtotal - discountValue;
        if (total < 0) total = 0;

        String formattedSubtotal = CurrencyFormatter.format(subtotal);
        String formattedDiscount = CurrencyFormatter.format(Math.max(0, discountValue));
        String formattedTotal = CurrencyFormatter.format(total);

        totalLabel.setText("Total: " + formattedTotal + " (Subtotal: " + formattedSubtotal + ", Discount: " + formattedDiscount + ")");
    }

    private double parseDoubleOrZero(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void showSaleDetails(Sale sale) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sale Details");
        alert.setHeaderText("Sale ID: " + sale.getId() + " - Total: " + CurrencyFormatter.format(sale.getTotalPrice()));

        StringBuilder details = new StringBuilder();
        details.append("Products Sold:\n\n");

        for (CartItem item : sale.getItems()) {
            details.append(String.format("%s\n", item.getProductName()));
            details.append(String.format("  Quantity: %d\n", item.getQuantity()));
            details.append(String.format("  Unit Price: %s\n", CurrencyFormatter.format(item.getUnitPrice())));
            details.append(String.format("  Subtotal: %s\n\n", CurrencyFormatter.format(item.getSubtotal())));
        }

        if (sale.getDiscountPercent() > 0) {
            details.append(String.format("Discount: %.1f%%\n", sale.getDiscountPercent()));
        }
        if (sale.getDiscountAmount() > 0) {
            details.append(String.format("Discount Amount: %s\n", CurrencyFormatter.format(sale.getDiscountAmount())));
        }

        alert.setContentText(details.toString());
        alert.show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) totalLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToDashboard() {
        goBack(); // Same as goBack for now
    }

    @FXML
    private void goToProducts() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/products.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) totalLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToWarehouse() {
        // Placeholder - could implement warehouse view later
        showAlert("Info", "Warehouse feature coming soon!");
    }

    @FXML
    private void goToNotes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/notes.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) totalLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToSettings() {
        // Placeholder - could implement settings view later
        showAlert("Info", "Settings feature coming soon!");
    }
}
