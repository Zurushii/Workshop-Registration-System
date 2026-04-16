package com.example.workshop.controller;

import com.example.workshop.dao.WorkshopDAO;
import com.example.workshop.dao.WorkshopRequestDAO;
import com.example.workshop.util.DatabaseConnection;
import com.example.workshop.util.SceneSwitcher;
import com.example.workshop.util.SessionManager;

import java.sql.*;

import com.example.workshop.dao.RegistrationDAO;
import com.example.workshop.dao.UserDAO;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class AdminDashboardController {

    @FXML private Label totalWorkshopsLabel;
    @FXML private Label totalRegistrationsLabel;
    @FXML private Label totalStudentsLabel;
    @FXML private Label totalRequestsLabel;
    
    @FXML
    public void initialize() {
        // Load total workshops
        int totalWorkshops = WorkshopDAO.getAllWorkshops().size();
        totalWorkshopsLabel.setText("Total: " + totalWorkshops);

        // Load total students (exclude admins)
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM users WHERE role <> 'admin'")) {

            if (rs.next()) {
                int totalStudents = rs.getInt("total");
                totalStudentsLabel.setText("Total: " + totalStudents);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        
        int pendingCount = WorkshopRequestDAO.getPendingRequestCount();
        totalRequestsLabel.setText("Pending: " + pendingCount);
    }

    @FXML
    private void handleViewWorkshops() {
        // TODO: switch to workshops management page
        SceneSwitcher.switchScene("admin-workshop.fxml", "Manage Workshops");
    }
    @FXML
    private void handleViewStudents() {
        // ✅ switch to students list page
        SceneSwitcher.switchScene("admin-view-students.fxml", "View Students");
    }
    @FXML
    private void handleViewRequests() {
        SceneSwitcher.switchScene("admin-workshop-requests.fxml", "Workshop Join Requests");
    }

    
    @FXML
    private void handleLogout() {
        // ✅ Clear the logged-in user
        SessionManager.clear();

        // ✅ Redirect to login page
        SceneSwitcher.switchScene("login.fxml", "Login");
    }

}
