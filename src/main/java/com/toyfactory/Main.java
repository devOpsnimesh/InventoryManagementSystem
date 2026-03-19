package com.toyfactory;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            System.out.println("[MAIN] Starting application...");

            // Ensure DB schema is ready before UI loads
            com.toyfactory.dao.DatabaseConnection.initializeSchema();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            if (loader.getLocation() == null) {
                System.err.println("[MAIN ERROR] login.fxml not found!");
                throw new RuntimeException("login.fxml not found in resources!");
            }

            System.out.println("[MAIN] Loading login FXML...");
            Scene scene = new Scene(loader.load(), 400, 300);

            System.out.println("[MAIN] Loading CSS...");
            String css = getClass().getResource("/css/style.css").toExternalForm();
            System.out.println("[MAIN] CSS URL: " + css);
            scene.getStylesheets().add(css);

            System.out.println("[MAIN] Setting stage...");
            stage.setTitle("Toy Factory Nepal - Login");
            stage.setScene(scene);
            stage.show();

            System.out.println("[MAIN] Application started successfully!");
        } catch (Exception e) {
            System.err.println("[MAIN ERROR] Failed to start application: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public static void main(String[] args) {
        System.out.println("[MAIN] Launching JavaFX application...");
        launch();
    }
}

