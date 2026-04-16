package com.example.workshop.controller;

import javafx.scene.control.Button;

import com.example.workshop.model.User;
import com.example.workshop.util.SceneSwitcher;
import com.example.workshop.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileController {

    @FXML
    private Label usernameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label programLabel;

    @FXML
    private Label roleLabel;
    
    @FXML
    private Button backButton;

    @FXML
    private Button editButton;


    @FXML
    public void initialize() {
        // Get the currently logged-in user
        User currentUser = SessionManager.getCurrentUser();

        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            emailLabel.setText(currentUser.getEmail());
            phoneLabel.setText(currentUser.getPhone());
            programLabel.setText(currentUser.getProgram());
            roleLabel.setText(currentUser.getRole());
        } else {
            usernameLabel.setText("N/A");
            emailLabel.setText("N/A");
            phoneLabel.setText("N/A");
            programLabel.setText("N/A");
            roleLabel.setText("N/A");
        }
    }
    
    @FXML
    private void handleBack() {
        // Switch back to dashboard scene
        SceneSwitcher.switchScene("student-dashboard.fxml", "Student Dashboard");
    }

    /**
     * Handle Edit button → go to edit profile page
     */
    @FXML
    private void handleEditProfile() {
        // Switch to edit profile scene
        SceneSwitcher.switchScene("edit-profile.fxml", "Edit Profile Page");
    }
}
