package com.billing.app;

import com.billing.database.DatabaseInitializer;
import com.billing.util.Alerts;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.sql.SQLException;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            DatabaseInitializer.initialize();
        } catch (SQLException e) {
            Alerts.error("Could not set up the database: " + e.getMessage());
            Platform.exit();
            return;
        }

        Label label = new Label("Billing & Inventory Management");
        Scene scene = new Scene(label, 1100, 700);

        stage.setTitle("Billing & Inventory Management");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
