package com.example.workshop.controller;

import com.example.workshop.model.User;
import com.example.workshop.util.DatabaseConnection;
import com.example.workshop.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AdminEditStudentController {

    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtProgram;
    @FXML private GridPane formGrid;

    private User student;

    // Called from SceneSwitcher to preload student data
    public void setStudent(User student) {
        this.student = student;
        txtUsername.setText(student.getUsername());
        txtEmail.setText(student.getEmail());
        txtPhone.setText(student.getPhone());
        txtProgram.setText(student.getProgram());
    }
    
    @FXML
    private void initialize() {
        // Make all text fields auto-resize based on GridPane width
        txtUsername.prefWidthProperty().bind(formGrid.widthProperty().multiply(0.6));
        txtEmail.prefWidthProperty().bind(formGrid.widthProperty().multiply(0.6));
        txtPhone.prefWidthProperty().bind(formGrid.widthProperty().multiply(0.6));
        txtProgram.prefWidthProperty().bind(formGrid.widthProperty().multiply(0.6));
    }


    @FXML
    private void handleSave() {
        if (student == null) return;

        student.setUsername(txtUsername.getText());
        student.setEmail(txtEmail.getText());
        student.setPhone(txtPhone.getText());
        student.setProgram(txtProgram.getText());
        // ✅ Role is fixed
        student.setRole("Student");

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE users SET username=?, email=?, phone=?, program=?, role=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, student.getUsername());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getPhone());
            stmt.setString(4, student.getProgram());
            stmt.setString(5, student.getRole());
            stmt.setInt(6, student.getId());
            stmt.executeUpdate();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Student updated successfully!");
            alert.showAndWait();

            // Go back to students list
            SceneSwitcher.switchScene("admin-view-students.fxml", "Manage Students Account");

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Database Error");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleBack() {
        SceneSwitcher.switchScene("admin-view-students.fxml", "Manage Students Account");
    }
}
