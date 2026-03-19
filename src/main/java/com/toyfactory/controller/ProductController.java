package com.toyfactory.controller;

import com.toyfactory.session.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.toyfactory.model.Product;
import com.toyfactory.service.ProductService;

public class ProductController {

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, Integer> idColumn;

    @FXML
    private TableColumn<Product, String> nameColumn;

    @FXML
    private TableColumn<Product, String> categoryColumn;

    @FXML
    private TableColumn<Product, Double> priceColumn;

    @FXML
    private TableColumn<Product, Integer> quantityColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextField categoryField;

    @FXML
    private TextField priceField;

    @FXML
    private TextField quantityField;

    @FXML
    private Button saveButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button clearButton;

    private ProductService productService = ProductService.getInstance();
    private Product selectedProduct;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSelectionListener();
        loadProducts();

        // Role-based access: Staff can add/edit products, but cannot delete them
        if (UserSession.getInstance().isStaff()) {
            deleteButton.setDisable(true);
        }
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        nameColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        categoryColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategory()));
        
        // Format price column with Nepali Rupees
        priceColumn.setCellFactory(column -> new javafx.scene.control.TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(com.toyfactory.util.CurrencyFormatter.format(price));
                }
            }
        });
        priceColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrice()).asObject());
        
        quantityColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getQuantity()).asObject());
    }

    private void loadProducts() {
        ObservableList<Product> products = FXCollections.observableArrayList(productService.getAllProducts());
        productTable.setItems(products);

        // Refresh table and attempt to keep the selection on the updated product
        productTable.refresh();
        if (selectedProduct != null) {
            productTable.getSelectionModel().select(findProductIndex(selectedProduct.getId(), products));
        }
    }

    private int findProductIndex(int productId, ObservableList<Product> products) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == productId) {
                return i;
            }
        }
        return -1;
    }

    private void setupSelectionListener() {
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedProduct = newSelection;
            if (newSelection != null) {
                nameField.setText(newSelection.getName());
                categoryField.setText(newSelection.getCategory());
                priceField.setText(String.valueOf(newSelection.getPrice()));
                quantityField.setText(String.valueOf(newSelection.getQuantity()));
                saveButton.setText("Save Changes");
            } else {
                clearFields();
            }
        });
    }

    @FXML
    private void saveProduct() {

        try {
            String name = nameField.getText();
            String category = categoryField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            if (name.isEmpty() || category.isEmpty()) {
                showAlert("Validation Error", "All fields are required");
                return;
            }

            if (selectedProduct != null) {
                // Update existing product (persisted)
                Product updated = new Product(selectedProduct.getId(), name, category, price, quantity);
                boolean updatedOk = productService.updateProduct(updated);
                if (updatedOk) {
                    showAlert("Success", "Product updated successfully");
                } else {
                    showAlert("Error", "Failed to update product");
                }
            } else {
                // Add new product (persisted)
                Product product = new Product(name, category, price, quantity);
                Product created = productService.addProduct(product);
                if (created != null) {
                    showAlert("Success", "Product added successfully");
                } else {
                    showAlert("Error", "Failed to add product");
                }
            }

            clearFields();
            loadProducts();
            productTable.refresh();
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid price or quantity");
        }
    }

    @FXML
    private void updateProduct() {
        // Update button uses the same logic as save (will update when a product is selected)
        saveProduct();
    }

    @FXML
    private void deleteProduct() {
        if (UserSession.getInstance().isStaff()) {
            showAlert("Access Denied", "Staff users cannot delete products.");
            return;
        }

        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            productService.deleteProduct(selected.getId());
            loadProducts();
            showAlert("Success", "Product deleted");
        } else {
            showAlert("Warning", "Select a product first");
        }
    }

    @FXML
    private void clearFields() {
        selectedProduct = null;
        nameField.clear();
        categoryField.clear();
        priceField.clear();
        quantityField.clear();
        saveButton.setText("Add Product");
        productTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) productTable.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
