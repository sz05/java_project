package com.billing.app;

import com.billing.util.Alerts;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class AppNavigator {

    private static BorderPane mainLayout;

    public static void setMainLayout(BorderPane layout) {
        mainLayout = layout;
    }

    public static void showScreen(String fxmlFile) {
        try {
            Parent screen = FXMLLoader.load(AppNavigator.class.getResource("/fxml/" + fxmlFile));
            mainLayout.setCenter(screen);
        } catch (IOException e) {
            Alerts.error("Could not open screen: " + e.getMessage());
        }
    }
}
