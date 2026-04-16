package com.example.workshop.controller;

import com.example.workshop.dao.WorkshopDAO;
import com.example.workshop.dao.WorkshopRequestDAO;
import com.example.workshop.model.Workshop;
import com.example.workshop.model.WorkshopRequest;
import com.example.workshop.util.SceneSwitcher;
import com.example.workshop.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboardController {

    @FXML private Label welcomeText;
    @FXML private Button logoutButton;
    @FXML private Button requestButton;

    // ===== Available Workshops Table =====
    @FXML private VBox availableWorkshopsPane;
    @FXML private TableView<Workshop> workshopTable;
    @FXML private TableColumn<Workshop, String> colTitle;
    @FXML private TableColumn<Workshop, String> colDescription;
    @FXML private TableColumn<Workshop, String> colDate;
    @FXML private TableColumn<Workshop, String> colTime;
    @FXML private TableColumn<Workshop, String> colLocation;
    @FXML private TableColumn<Workshop, String> colCapacity;
    @FXML private Label messageLabel;

    // ===== My Requests Table =====
    @FXML private VBox myRequestsPane; 
    @FXML private TableView<WorkshopRequest> myRequestsTable; 
    @FXML private TableColumn<WorkshopRequest, String> reqColTitle; 
    @FXML private TableColumn<WorkshopRequest, String> reqColDate;  
    @FXML private TableColumn<WorkshopRequest, String> reqColTime;  
    @FXML private TableColumn<WorkshopRequest, String> reqColStatus; 
    
    @FXML private ComboBox<String> filterComboBox;

    private int loggedInStudentId;

    @FXML
    public void initialize() {
        // Get current student
        if (SessionManager.getCurrentUser() != null) {
            loggedInStudentId = SessionManager.getCurrentUser().getId();
            String username = SessionManager.getCurrentUser().getUsername();
            welcomeText.setText("Welcome, " + username + "!");
        } else {
            welcomeText.setText("Welcome to the Student Dashboard!");
        }
        
        filterComboBox.getItems().addAll("All", "Active", "Completed", "Cancelled");
        filterComboBox.setValue("All"); // default filter

        // Available Workshops table setup
        colTitle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));
        colDescription.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));
        colDate.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        ));
        colTime.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        colLocation.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLocation()));
        colCapacity.setCellValueFactory(cell -> new SimpleStringProperty(
                (cell.getValue().getTotalCapacity() - cell.getValue().getCapacity()) + " / " + cell.getValue().getTotalCapacity()
        ));

        workshopTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection == null) {
                requestButton.setDisable(true);
                messageLabel.setText("");
                return;
            }

            String status = newSelection.getStatus();

            if ("Completed".equalsIgnoreCase(status)) {
                requestButton.setDisable(true);
                messageLabel.setText("✅ This workshop has been completed.");
                messageLabel.setStyle("-fx-text-fill: green;");
            } 
            else if ("Cancelled".equalsIgnoreCase(status)) {
                requestButton.setDisable(true);
                messageLabel.setText("❌ This workshop has been cancelled.");
                messageLabel.setStyle("-fx-text-fill: red;");
            } 
            else if ("Ongoing".equalsIgnoreCase(status)) {
                requestButton.setDisable(true);
                messageLabel.setText("🟠 This workshop is currently ongoing. Requests are closed.");
                messageLabel.setStyle("-fx-text-fill: orange;");
            } 
            else { // Active or any other status
                requestButton.setDisable(false);
                messageLabel.setText("");
            }
        });


        // Load data
        loadAvailableWorkshops();
        requestButton.setDisable(true);
        filterComboBox.setOnAction(event -> loadAvailableWorkshops());
    }

    // ===== Load Available Workshops =====
    private void loadAvailableWorkshops() {
        List<Workshop> workshops = WorkshopDAO.getAllWorkshops();
        String selectedFilter = filterComboBox.getValue();

        List<Workshop> filtered = new ArrayList<>();
        for (Workshop w : workshops) {
            // Apply status filter
            if (!"All".equalsIgnoreCase(selectedFilter) &&
                !w.getStatus().equalsIgnoreCase(selectedFilter)) {
                continue;
            }

            // Count approved requests
            int approvedCount = WorkshopRequestDAO.getApprovedRequestCountByWorkshop(w.getId());
            w.setCapacity(approvedCount);

            // Check if the student already requested
            WorkshopRequest request = WorkshopRequestDAO.getRequest(loggedInStudentId, w.getId());
            if (request != null) {
                w.setStatus(request.getStatus());
            } else {
                // Only set "Not Requested" if the workshop is active
                if ("Active".equalsIgnoreCase(w.getStatus())) {
                    w.setStatus("Not Requested");
                }
            }

            filtered.add(w);
        }

        ObservableList<Workshop> workshopList = FXCollections.observableArrayList(filtered);

        colCapacity.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCapacity() + " / " + cell.getValue().getTotalCapacity()
        ));

        workshopTable.setItems(workshopList);
    }

    // ===== Load My Requests Table =====
    private void loadMyRequests() {
        List<WorkshopRequest> requests = WorkshopRequestDAO.getRequestsByStudent(loggedInStudentId);
        ObservableList<WorkshopRequest> requestList = FXCollections.observableArrayList(requests);

        reqColTitle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getWorkshopTitle()));
        reqColDate.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getRequestDate().toLocalDate().toString()
        ));
        reqColTime.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getRequestDate().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        // ✅ Color-coded Status
        reqColStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        reqColStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "Pending" -> setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                        case "Approved" -> setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                        case "Rejected" -> setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        myRequestsTable.setItems(requestList);
    }

    // ===== Request to Join Workshop =====
    @FXML
    private void handleRequestToJoin() {
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            messageLabel.setText("⚠ Please select a workshop first.");
            messageLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // 🔹 1. Check workshop status
        String status = selected.getStatus();
        if ("Completed".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
            messageLabel.setText("🚫 You cannot request to join a " + status.toLowerCase() + " workshop.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // 🔹 2. Check if workshop is already full
        if (selected.getCapacity() >= selected.getTotalCapacity()) {
            messageLabel.setText("❌ This workshop is already full.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // 🔹 3. Check if student already has a request
        WorkshopRequest existingRequest = WorkshopRequestDAO.getRequest(loggedInStudentId, selected.getId());
        if (existingRequest != null) {
            messageLabel.setText("⏳ You have already requested to join this workshop. Check 'My Requests' for status.");
            messageLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // 🔹 4. Proceed to create request
        WorkshopRequest request = new WorkshopRequest(loggedInStudentId, selected.getId(), "Pending");
        boolean success = WorkshopRequestDAO.createRequest(request);

        if (success) {
        	loadAvailableWorkshops();
            loadMyRequests();
            
            messageLabel.setText("✅ Request sent for " + selected.getTitle() + ". Check 'My Requests' for status.");
            messageLabel.setStyle("-fx-text-fill: green;");
        } else {
            messageLabel.setText("⚠ An error occurred. Please try again.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
       
    }


    @FXML
    private void handleCancelRequest() {
        WorkshopRequest selected = myRequestsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean success = WorkshopRequestDAO.deleteRequest(selected.getId());
            if (success) {
                showMessage("❌ Request canceled for " + selected.getWorkshopTitle(), "red");
                loadMyRequests();
                loadAvailableWorkshops();
            } else {
                showMessage("⚠ Unable to cancel request.", "orange");
            }
        } else {
            showMessage("⚠ Please select a request to cancel.", "orange");
        }
    }
    
    

    @FXML
    private void handleMyRequests() {
        loadMyRequests();
        availableWorkshopsPane.setVisible(false);
        myRequestsPane.setVisible(true);
        messageLabel.setText("");
    }

    @FXML
    private void handleBackToWorkshops() {
        myRequestsPane.setVisible(false);
        availableWorkshopsPane.setVisible(true);
        messageLabel.setText("");
    }

    @FXML
    private void handleLogout() {
        SessionManager.clear();
        SceneSwitcher.switchScene("login.fxml", "Login");
    }

    @FXML
    private void handleProfile() {
        SceneSwitcher.switchScene("profile.fxml", "Profile Page");
    }

    private void showMessage(String message, String colorHex) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + colorHex + ";");
    }
}
