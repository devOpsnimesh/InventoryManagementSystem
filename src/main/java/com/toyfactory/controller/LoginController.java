package com.toyfactory.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Clear previous error
        errorLabel.setText("");

        System.out.println("[LOGIN] Attempt - Email: '" + email + "', Password: '" + password + "'");

        // Simple login check (admin + staff roles)
        com.toyfactory.model.User user = null;
        String role = null;

        if (email.equals("admin") && password.equals("123")) {
            role = "ADMIN";
            user = new com.toyfactory.model.User(email, "", role);
        } else if (email.equals("staff") && password.equals("123")) {
            role = "STAFF";
            user = new com.toyfactory.model.User(email, "", role);
        }

        if (user != null) {
            com.toyfactory.session.UserSession.getInstance().login(user);
            try {
                System.out.println("[LOGIN] Credentials valid, loading dashboard... (role=" + role + ")");

                // Load dashboard
            java.net.URL dashboardFxmlUrl = getClass().getResource("/fxml/dashboard.fxml");
            if (dashboardFxmlUrl == null) {
                throw new IllegalStateException("Could not find /fxml/dashboard.fxml on the classpath");
            }

            FXMLLoader loader = new FXMLLoader(dashboardFxmlUrl);
            Scene scene = new Scene(loader.load(), 1200, 800);

            java.net.URL cssUrl = getClass().getResource("/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            } else {
                System.err.println("[LOGIN WARNING] Could not find /css/style.css on the classpath.");
            } 

            // Get current stage
            Stage stage = (Stage) emailField.getScene().getWindow();

            // Switch scene
            stage.setScene(scene);
            stage.setTitle("Toy Factory Nepal - Dashboard (" + role + ")");
            System.out.println("[LOGIN] Dashboard loaded successfully!");

            } catch (Exception e) {
                System.err.println("[LOGIN ERROR] Failed to load dashboard: " + e.getMessage());
                e.printStackTrace();

                // Write stack trace to a local file for debugging
                try {
                    java.nio.file.Path logPath = java.nio.file.Paths.get("target", "dashboard-load-error.log");
                    java.nio.file.Files.createDirectories(logPath.getParent());
                    try (java.io.PrintWriter out = new java.io.PrintWriter(java.nio.file.Files.newBufferedWriter(logPath))) {
                        out.println("=== Dashboard Load Error ===");
                        out.println(java.time.ZonedDateTime.now());
                        e.printStackTrace(out);
                    }
                } catch (Exception ioEx) {
                    System.err.println("[LOGIN ERROR] Failed to write error log: " + ioEx.getMessage());
                }

                errorLabel.setText("⚠ Error loading dashboard: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        } else {
            System.out.println("[LOGIN] Invalid credentials!");
            errorLabel.setText("❌ Invalid email or password. Please try again.");
        }
    }
}
