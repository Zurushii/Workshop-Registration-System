package com.example.workshop.controller;

import com.example.workshop.model.User;
import com.example.workshop.util.DatabaseConnection;
import com.example.workshop.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ViewStudentProfileController {

    @FXML private Label lblUsername;
    @FXML private Label lblEmail;
    @FXML private Label lblPhone;
    @FXML private Label lblProgram;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;

    private User user; // holds the selected user

    // Called by SceneSwitcher when passing data
    public void setUser(User user) {
        this.user = user;
        loadUserDetails();
    }

    private void loadUserDetails() {
        if (user != null) {
            lblUsername.setText(user.getUsername());
            lblEmail.setText(user.getEmail());
            lblPhone.setText((user.getPhone() != null ? user.getPhone() : "N/A"));
            lblProgram.setText((user.getProgram() != null ? user.getProgram() : "N/A"));
        }
    }

    @FXML
    private void handleEdit() {
        // ✅ Navigate to edit-student page
        SceneSwitcher.switchSceneWithData("admin-edit-student.fxml", "Edit Student",
            controller -> {
                if (controller instanceof AdminEditStudentController editController) {
                    editController.setStudent(user); // updated to match AdminEditStudentController
                }
            }
        );
    }

    @FXML
    private void handleDelete() {
        if (user == null) return;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM users WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, user.getId());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Student deleted successfully!");
                alert.showAndWait();

                // ✅ Go back to students list after delete
                SceneSwitcher.switchScene("admin-view-students.fxml", "View Students");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        SceneSwitcher.switchScene("admin-view-students.fxml", "View Students");
    }
}
