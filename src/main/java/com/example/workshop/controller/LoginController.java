package com.example.workshop.controller;

import com.example.workshop.dao.UserDAO;
import com.example.workshop.model.User;
import com.example.workshop.util.SceneSwitcher;
import com.example.workshop.util.SessionManager;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField emailField;   // was usernameField
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("⚠ Please enter both email and password.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        User user = UserDAO.getUserByEmail(email);

        if (user != null && user.getPassword().equals(password)) {
            // ✅ Save user in SessionManager
            SessionManager.setCurrentUser(user);

            messageLabel.setText("✅ Login successful!");
            messageLabel.setStyle("-fx-text-fill: green;");

            if ("admin".equalsIgnoreCase(user.getRole())) {
                SceneSwitcher.switchScene("admin-dashboard.fxml", "Admin Dashboard");
            } else {
                SceneSwitcher.switchScene("student-dashboard.fxml", "Student Dashboard");
            }

        } else {
            // ❌ Invalid login
            messageLabel.setText("❌ Invalid email or password.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
    
    @FXML
    private void handleRegister() {
        SceneSwitcher.switchScene("register.fxml", "Register Page");
    }
}
