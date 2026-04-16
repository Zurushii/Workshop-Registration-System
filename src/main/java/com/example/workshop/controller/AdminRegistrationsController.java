package com.example.workshop.controller;

import com.example.workshop.dao.RegistrationDAO;
import com.example.workshop.model.Registration;
import com.example.workshop.util.SceneSwitcher;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class AdminRegistrationsController {

    @FXML private TableView<Registration> registrationsTable;
    @FXML private TableColumn<Registration, String> colWorkshopTitle;
    @FXML private TableColumn<Registration, String> colStudentUsername;

    @FXML
    public void initialize() {
        colWorkshopTitle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getWorkshopTitle()));
        colStudentUsername.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStudentUsername()));

        loadRegistrations();
    }

    private void loadRegistrations() {
        List<Registration> registrations = RegistrationDAO.getAllRegistrations();
        ObservableList<Registration> regList = FXCollections.observableArrayList(registrations);
        registrationsTable.setItems(regList);
    }

    @FXML
    private void handleBack() {
        SceneSwitcher.switchScene("admin-dashboard.fxml", "Admin Dashboard");
    }
    
    @FXML
    private void handleCancelRegistration() {
        Registration selected = registrationsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean success = RegistrationDAO.deleteRegistration(selected.getId(), selected.getWorkshopId());
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, 
                    "✅ Registration canceled for " + selected.getStudentUsername() 
                    + " in " + selected.getWorkshopTitle(), ButtonType.OK);
                alert.showAndWait();
                loadRegistrations(); // refresh list
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "❌ Failed to cancel registration.", ButtonType.OK);
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING, "⚠ Please select a registration to cancel.", ButtonType.OK);
            alert.showAndWait();
        }
    }
}
