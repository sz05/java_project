package com.billing.app;

import com.billing.util.Alerts;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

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

    public static void showDialog(Parent form, String title) {
        Scene scene = new Scene(form);
        scene.getStylesheets().add(AppNavigator.class.getResource("/css/style.css").toExternalForm());

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(scene);
        stage.showAndWait();
    }
}
