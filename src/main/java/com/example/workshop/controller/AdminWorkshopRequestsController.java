package com.example.workshop.controller;

import com.example.workshop.dao.RegistrationDAO;
import com.example.workshop.dao.WorkshopDAO;
import com.example.workshop.dao.WorkshopRequestDAO;
import com.example.workshop.model.WorkshopRequest;
import com.example.workshop.util.SceneSwitcher;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.event.ActionEvent;

import java.util.ArrayList;
import java.util.List;import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;


public class AdminWorkshopRequestsController {

    @FXML
    private TableView<WorkshopRequest> requestTable;

    @FXML
    private TableColumn<WorkshopRequest, Integer> colNumber;

    @FXML
    private TableColumn<WorkshopRequest, String> colStudent;

    @FXML
    private TableColumn<WorkshopRequest, String> colWorkshop;

    @FXML
    private TableColumn<WorkshopRequest, String> colStatus;

    @FXML
    private TableColumn<WorkshopRequest, String> colDate;

    @FXML
    private Label messageLabel;
    
    @FXML private TextField searchField;
    
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    private ComboBox<String> workshopFilter;

    private FilteredList<WorkshopRequest> filteredList;

    private final WorkshopRequestDAO requestDAO = new WorkshopRequestDAO();

    private ObservableList<WorkshopRequest> requestList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup table columns
    	colNumber.setCellValueFactory(col ->
        new javafx.beans.property.ReadOnlyObjectWrapper<>(requestTable.getItems().indexOf(col.getValue()) + 1));
        colStudent.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStudentName()));
        colWorkshop.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getWorkshopTitle()));
        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));
        colDate.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRequestDate().toString()));

        loadRequests();
        setupFilters();
        colNumber.setSortable(false);
    }
    
    private void setupFilters() {
        filteredList = new FilteredList<>(requestList, p -> true);

        // Add "All" options
        statusFilter.setItems(FXCollections.observableArrayList("Status (All)", "Pending", "Approved", "Rejected"));
        statusFilter.setValue("Status (All)"); // default

        List<String> workshops = new ArrayList<>(
                requestList.stream()
                        .map(WorkshopRequest::getWorkshopTitle)
                        .distinct()
                        .toList()
        );
        workshops.add(0, "Workshop (All)"); // now safe
        workshopFilter.setItems(FXCollections.observableArrayList(workshops));
        workshopFilter.setValue("Workshop (All)"); // default

        // Add listeners
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        workshopFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // Bind filtered data to table
        SortedList<WorkshopRequest> sortedList = new SortedList<>(filteredList);
        sortedList.comparatorProperty().bind(requestTable.comparatorProperty());
        requestTable.setItems(sortedList);
    }


    private void applyFilters() {
        String searchText = searchField.getText();
        String selectedStatus = statusFilter.getValue();
        String selectedWorkshop = workshopFilter.getValue();

        filteredList.setPredicate(request -> {
            boolean statusMatch = (selectedStatus == null || selectedStatus.isEmpty() || selectedStatus.equals("Status (All)")) ||
                    request.getStatus().equalsIgnoreCase(selectedStatus);

            boolean workshopMatch = (selectedWorkshop == null || selectedWorkshop.isEmpty() || selectedWorkshop.equals("Workshop (All)")) ||
                    request.getWorkshopTitle().equalsIgnoreCase(selectedWorkshop);

            boolean searchMatch = (searchText == null || searchText.isEmpty()) ||
                    request.getStudentName().toLowerCase().contains(searchText.toLowerCase());

            return statusMatch && workshopMatch && searchMatch;
        });
    }


    private void loadRequests() {
        List<WorkshopRequest> requests = requestDAO.getAllRequests();
        requestList.setAll(requests);

        if (filteredList != null) {
            applyFilters(); // reapply filters after refresh
        }
    }

    @FXML
    private void handleApproveRequest() {
        WorkshopRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a request to approve.", "#e74c3c");
            return;
        }

        if (!"Pending".equalsIgnoreCase(selected.getStatus())) {
            showMessage("Only pending requests can be approved.", "#e74c3c");
            return;
        }

        int workshopId = selected.getWorkshopId();

        // ✅ Check capacity
        if (WorkshopDAO.hasAvailableCapacity(workshopId)) {
            // Approve request normally
            boolean success = WorkshopRequestDAO.updateRequestStatus(selected.getId(), "Approved");
            if (success) {
                showMessage("Request approved successfully.", "#2ecc71");
            } else {
                showMessage("Failed to approve request. Please try again.", "#f39c12");
            }
        } else {
            // Automatically reject request because workshop is full
            WorkshopRequestDAO.updateRequestStatus(selected.getId(), "Rejected");
            showMessage("Workshop is full. Request automatically rejected.", "#e67e22");
        }

        loadRequests();
        AdminWorkshopsController.refreshWorkshops();
    }

    @FXML
    private void handleRejectRequest() {
        WorkshopRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a request to reject.", "#e74c3c");
            return;
        }

        if (!"Pending".equalsIgnoreCase(selected.getStatus())) {
            showMessage("Only pending requests can be rejected.", "#e74c3c");
            return;
        }

        requestDAO.updateRequestStatus(selected.getId(), "Rejected");
        showMessage("Request rejected successfully.", "#e74c3c");
        loadRequests();
        AdminWorkshopsController.refreshWorkshops();
    }
    
    @FXML
    private void handleDeleteRequest(ActionEvent event) {
        WorkshopRequest selectedRequest = requestTable.getSelectionModel().getSelectedItem();

        if (selectedRequest == null) {
            showAlert("No Selection", "Please select a request to delete.");
            return;
        }

        String status = selectedRequest.getStatus();
        if (!status.equalsIgnoreCase("Approved") && !status.equalsIgnoreCase("Rejected")) {
            showAlert("Cannot Delete", "You can only delete requests that are Accepted or Rejected.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Are you sure you want to delete this request?");
        confirm.setContentText("This action cannot be undone.");

        if (confirm.showAndWait().get() == ButtonType.OK) {
        	WorkshopRequestDAO.deleteRequest(selectedRequest.getId());
            loadRequests();
            showMessage("Request deleted successfully.", "#2ecc71");
        }
    }

    @FXML
    private void handleRefresh() {
        loadRequests();
        showMessage("List refreshed.", "#2ecc71");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneSwitcher.switchScene("admin-dashboard.fxml", "Admin Dashboard");
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @FXML
    private void handleClearFilters() {
        statusFilter.setValue("Status (All)");       // reset to default
        workshopFilter.setValue("Workshop (All)");  // reset to default
        searchField.clear();                         // clear search
        applyFilters();
        showMessage("Filters cleared.", "#2ecc71");
    }


}
