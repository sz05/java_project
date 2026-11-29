package com.billing.app;

import com.billing.util.Alerts;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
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

    public static void showImage(String path, String title) {
        File file = new File(path);
        if (!file.exists()) {
            Alerts.error("The bill photo could not be found: " + path);
            return;
        }

        ImageView imageView = new ImageView(new Image(file.toURI().toString()));
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(700);

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(new ScrollPane(imageView), 720, 600));
        stage.show();
    }
}
