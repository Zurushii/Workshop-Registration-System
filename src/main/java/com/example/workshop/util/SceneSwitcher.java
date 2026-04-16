package com.example.workshop.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class SceneSwitcher {

    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static void switchScene(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/fxml/" + fxmlFile));
            Parent root = loader.load();

            Scene scene = new Scene(root);

            // Always load your stylesheet
            scene.getStylesheets().add(SceneSwitcher.class.getResource("/css/style.css").toExternalForm());

            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading FXML file: " + fxmlFile);
        }
    }

    // 🔹 New method: switch scene and pass data to controller
    public static <T> void switchSceneWithData(String fxmlFile, String title, Consumer<T> controllerConsumer) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource("/fxml/" + fxmlFile));
            Parent root = loader.load();

            // Get the controller and pass data through Consumer
            T controller = loader.getController();
            controllerConsumer.accept(controller);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(SceneSwitcher.class.getResource("/css/style.css").toExternalForm());

            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading FXML file with data: " + fxmlFile);
        }
    }
}
