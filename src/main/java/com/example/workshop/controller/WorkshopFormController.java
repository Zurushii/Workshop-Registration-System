package com.example.workshop.controller;

import com.example.workshop.dao.WorkshopDAO;
import com.example.workshop.model.Workshop;
import com.example.workshop.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class WorkshopFormController {

    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField locationField;
    @FXML private TextField capacityField;
    @FXML private Label messageLabel;

    private static Workshop editingWorkshop = null; // null = add mode, not null = edit mode

    // Called by AdminWorkshopsController before switching scenes
    public static void setEditingWorkshop(Workshop workshop) {
        editingWorkshop = workshop;
    }

    @FXML
    public void initialize() {
        if (editingWorkshop != null) {
            // Edit mode → pre-fill fields
            formTitle.setText("Edit Workshop");
            titleField.setText(editingWorkshop.getTitle());
            descriptionField.setText(editingWorkshop.getDescription());
            datePicker.setValue(editingWorkshop.getDate());
            timeField.setText(editingWorkshop.getTime().toString());
            locationField.setText(editingWorkshop.getLocation());
            capacityField.setText(String.valueOf(editingWorkshop.getTotalCapacity()));
        } else {
            // Add mode
            formTitle.setText("Add Workshop");
        }
    }

    @FXML
    private void handleSave() {
        try {
            String title = titleField.getText();
            String description = descriptionField.getText();
            LocalDate date = datePicker.getValue();
            LocalTime time = LocalTime.parse(timeField.getText());
            String location = locationField.getText();
            int totalCapacity = Integer.parseInt(capacityField.getText());

            boolean success;
            if (editingWorkshop == null) {
                // Add new
                Workshop newWorkshop = new Workshop(0, title, description, date, time, location, totalCapacity, totalCapacity);
                success = WorkshopDAO.insertWorkshop(newWorkshop);
            } else {
                // Edit existing
                editingWorkshop.setTitle(title);
                editingWorkshop.setDescription(description);
                editingWorkshop.setDate(date);
                editingWorkshop.setTime(time);
                editingWorkshop.setLocation(location);
                editingWorkshop.setTotalCapacity(totalCapacity);

                success = WorkshopDAO.updateWorkshop(editingWorkshop);
            }

            if (success) {
                messageLabel.setText("✅ Workshop saved successfully!");
                messageLabel.setStyle("-fx-text-fill: green;");
                // Reset edit mode
                editingWorkshop = null;
                SceneSwitcher.switchScene("admin-workshop.fxml", "Manage Workshops");
            } else {
                messageLabel.setText("❌ Failed to save workshop.");
                messageLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (Exception e) {
            messageLabel.setText("⚠ Invalid input: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleCancel() {
        editingWorkshop = null; // reset
        SceneSwitcher.switchScene("admin-workshop.fxml", "Manage Workshops");
    }
}
