package com.example.workshop.controller;

import com.example.workshop.dao.UserDAO;
import com.example.workshop.model.User;
import com.example.workshop.util.SessionManager;
import com.example.workshop.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class EditProfileController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField programField;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;
    @FXML private GridPane formGrid;
    
    @FXML private Label messageLabel;

    private User currentUser;

    @FXML
    public void initialize() {
    	
        currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            usernameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail());
            phoneField.setText(currentUser.getPhone());
            programField.setText(currentUser.getProgram());
            
        }
        cancelButton.setOnAction(e -> SceneSwitcher.switchScene("profile.fxml" , "Edit Profile Page"));
        saveButton.setOnAction(e -> saveProfile());
        
     // Option 3: Auto-resize text fields to fit content
        autoResizeTextField(usernameField);
        autoResizeTextField(emailField);
        autoResizeTextField(phoneField);
        autoResizeTextField(programField);
    }
    
    private void saveProfile() {
        if (currentUser != null) {
            String newEmail = emailField.getText();
            String newPhone = phoneField.getText();

            // Check email
            User existingUserByEmail = UserDAO.getUserByEmail(newEmail);
            if (existingUserByEmail != null && existingUserByEmail.getId() != currentUser.getId()) {
                showMessage("Email already exists!", "red");
                return;
            }

            // Check phone
            User existingUserByPhone = UserDAO.getUserByPhone(newPhone);
            if (existingUserByPhone != null && existingUserByPhone.getId() != currentUser.getId()) {
                showMessage("Phone number already exists!", "red");
                return;
            }

            // Update user
            currentUser.setUsername(usernameField.getText());
            currentUser.setEmail(newEmail);
            currentUser.setPhone(newPhone);
            currentUser.setProgram(programField.getText());

            boolean success = UserDAO.updateUser(currentUser);
            if (success) {
                showMessage("Profile updated successfully!", "green");
                SessionManager.setCurrentUser(currentUser);
            } else {
                showMessage("Failed to update profile!", "red");
            }
        }
    }


    // Optional: showMessage method (if not already present)
    private void showMessage(String message, String color) {
        // You can use a Label in your form to display messages
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px;");
    }


    private void autoResizeTextField(TextField textField) {
        textField.textProperty().addListener((obs, oldText, newText) -> {
            double padding = 20; // extra padding for comfort
            textField.setPrefWidth(Math.max(150, newText.length() * 7 + padding));
        });

        // Initial width based on current text
        String initialText = textField.getText();
        double padding = 20;
        textField.setPrefWidth(Math.max(150, initialText.length() * 7 + padding));
    }
}
