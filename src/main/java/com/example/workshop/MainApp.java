package com.example.workshop;

import com.example.workshop.util.SceneSwitcher;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        // Initialize SceneSwitcher with primary stage
        SceneSwitcher.setStage(stage);

        // Open the login page as the first scene
        SceneSwitcher.switchScene("login.fxml", "University Workshop Registration");
    }

    public static void main(String[] args) {
        launch(args);
    }
}