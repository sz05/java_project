package com.billing.app;

import com.billing.database.DatabaseInitializer;
import com.billing.util.Alerts;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            DatabaseInitializer.initialize();
        } catch (SQLException e) {
            Alerts.error("Could not set up the database: " + e.getMessage());
            Platform.exit();
            return;
        }

        BorderPane root = FXMLLoader.load(getClass().getResource("/fxml/main.fxml"));
        AppNavigator.setMainLayout(root);
        AppNavigator.showScreen("home.fxml");

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        stage.setTitle("Billing & Inventory Management");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
