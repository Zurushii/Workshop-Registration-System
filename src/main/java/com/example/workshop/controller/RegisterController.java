package com.example.workshop.controller;

import com.example.workshop.dao.UserDAO;
import com.example.workshop.model.User;
import com.example.workshop.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField usernameField; // added
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField phoneField;
    @FXML private TextField programField;
    @FXML private Label messageLabel;

    
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String password = passwordField.getText().trim();
        String phone = phoneField.getText().trim();
        String program = programField.getText().trim();

        // Basic validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty() || program.isEmpty()) {
            messageLabel.setText("⚠ Please fill in all fields.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (!email.contains("@")) {
            messageLabel.setText("⚠ Invalid email format.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Check uniqueness
        if (UserDAO.getUserByEmail(email) != null) {
            messageLabel.setText("⚠ Email already registered.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        
        if (UserDAO.getUserByPhone(phone)!= null) {
        	messageLabel.setText("⚠ This phone number already been used");
        	  messageLabel.setStyle("-fx-text-fill: red;");
              return;
        }

        if (UserDAO.getUserByUsername(username) != null) {
            messageLabel.setText("⚠ Username already taken.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Create user (username + email + password + phone + program + role)
        User newUser = new User(username, password, "student", phone, email, program);
        boolean success = UserDAO.addUser(newUser);

        if (success) {
            messageLabel.setText("✅ Registration successful! Please login.");
            messageLabel.setStyle("-fx-text-fill: green;");
            clearFields();
            // Optionally switch back to login:
            SceneSwitcher.switchScene("login.fxml", "Login");
        } else {
            messageLabel.setText("❌ Registration failed. Try again.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleBack() {
        SceneSwitcher.switchScene("login.fxml", "Login");
    }

    private void clearFields() {
        usernameField.clear();
        emailField.clear();
        passwordField.clear();
        phoneField.clear();
        programField.clear();
    }
}
