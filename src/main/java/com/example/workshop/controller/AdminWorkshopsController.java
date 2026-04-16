package com.example.workshop.controller;

import com.example.workshop.dao.WorkshopDAO;
import com.example.workshop.dao.WorkshopRequestDAO;
import com.example.workshop.model.User;
import com.example.workshop.model.Workshop;
import com.example.workshop.util.SceneSwitcher;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;


import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

public class AdminWorkshopsController {

    @FXML private TableView<Workshop> workshopTable;
    @FXML private TableColumn<Workshop, Integer> colNumber;
    @FXML private TableColumn<Workshop, String> colTitle;
    @FXML private TableColumn<Workshop, String> colDate;
    @FXML private TableColumn<Workshop, String> colTime;
    @FXML private TableColumn<Workshop, String> colLocation;
    @FXML private TableColumn<Workshop, String> colCapacity;
    @FXML private TableColumn<Workshop, String> statusColumn;
    @FXML private TableColumn<Workshop, Void> colAction;


    @FXML private Label messageLabel;
    
    
    private static AdminWorkshopsController instance;

    private WorkshopDAO workshopDAO = new WorkshopDAO();

    @FXML
    public void initialize() {
    	instance = this;

        // Configure table columns
    	colNumber.setCellValueFactory(col -> new javafx.beans.property.ReadOnlyObjectWrapper<>(workshopTable.getItems().indexOf(col.getValue()) + 1));
        colTitle.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getTitle()));
        colDate.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        ));
        colTime.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        colLocation.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getLocation()));
        colCapacity.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCapacity() + " / " + cell.getValue().getTotalCapacity()
        ));
        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));
        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);

                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);

                    switch (status.toLowerCase()) {
                        case "completed" -> setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                        case "ongoing" -> setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                        case "cancelled" -> setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        default -> setStyle("-fx-text-fill: gray; -fx-font-weight: bold;");
                    }
                }
            }
        });
        

        loadWorkshops();
        colNumber.setSortable(false);
        addButtonToTable();
    }

    private void loadWorkshops() {
        List<Workshop> workshops = WorkshopDAO.getAllWorkshops();
        
        // Update status dynamically based on date
        for (Workshop workshop : workshops) {
            if (!"Completed".equalsIgnoreCase(workshop.getStatus())) {
                LocalDate today = LocalDate.now();
                if (workshop.getDate().isEqual(today)) {
                    workshop.setStatus("Ongoing");
                } else if (workshop.getDate().isAfter(today)) {
                    workshop.setStatus("Active");
                }
            }
        }
        
        ObservableList<Workshop> workshopList = FXCollections.observableArrayList(workshops);
        workshopTable.setItems(workshopList);
    }


    @FXML
    private void handleAddWorkshop() {
        SceneSwitcher.switchScene("workshop-form.fxml", "Add Workshop");
    }

    @FXML
    private void handleEditWorkshop() {
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            WorkshopFormController.setEditingWorkshop(selected);
            SceneSwitcher.switchScene("workshop-form.fxml", "Edit Workshop");
        } else {
            messageLabel.setText("⚠ Please select a workshop first.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
    
    @FXML
    private void handleCancelWorkshop() {
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("No Selection", "Please select a workshop first.");
            return;
        }

        // Prevent cancelling completed workshops
        if ("Completed".equalsIgnoreCase(selected.getStatus())) {
            showAlert("Invalid Action", "You cannot cancel a completed workshop.");
            return;
        }

        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Cancellation");
        confirm.setHeaderText("Cancel Workshop");
        confirm.setContentText(
            "Are you sure you want to cancel this workshop?\n\n"
            + selected.getTitle() + " (" + selected.getDate() + " " + selected.getTime() + ")\n\n"
            + "This will remove all related approved and pending requests."
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Update workshop status to Cancelled
                WorkshopDAO.updateStatus(selected.getId(), "Cancelled");

                // Delete related requests
                WorkshopRequestDAO.deleteRequestsByWorkshopId(selected.getId());

                // Refresh table
                loadWorkshops();

                showAlert("Workshop Cancelled",
                        "The workshop has been cancelled and all related requests were removed.");
            }
        });
    }


    @FXML
    private void handleDeleteWorkshop() {
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            messageLabel.setText("⚠ Please select a workshop first.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Workshop");
        confirm.setContentText("Are you sure you want to delete this workshop?\n\n"
                + selected.getTitle() + " (" + selected.getDate() + " " + selected.getTime() + ")");
        ButtonType result = confirm.showAndWait().orElse(ButtonType.CANCEL);

        if (result != ButtonType.OK) return;

        // Check if students are registered in workshop_requests
        if (WorkshopRequestDAO.getApprovedRequestCountByWorkshop(selected.getId()) > 0) {
            messageLabel.setText("❌ Cannot delete: students have approved requests.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        boolean deleted = WorkshopDAO.deleteWorkshop(selected.getId());
        if (deleted) {
            messageLabel.setText("🗑 Workshop deleted successfully.");
            messageLabel.setStyle("-fx-text-fill: green;");
            loadWorkshops(); // refresh table
        } else {
            messageLabel.setText("❌ Error deleting workshop.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
    
    @FXML
    private void handleExportToPDF() {
        Workshop selectedWorkshop = workshopTable.getSelectionModel().getSelectedItem();
        if (selectedWorkshop == null) {
            messageLabel.setText("⚠ Please select a workshop first.");
            return;
        }

        List<User> participants = workshopDAO.getApprovedParticipantsByWorkshopId(selectedWorkshop.getId());

        if (participants.isEmpty()) {
            messageLabel.setText("⚠ No approved participants for this workshop.");
            return;
        }

        try {
            // File chooser
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save PDF");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            fileChooser.setInitialFileName(
                    "Workshop_" + selectedWorkshop.getTitle().replaceAll("\\s+", "_") + "_Participants.pdf"
            );
            File file = fileChooser.showSaveDialog(workshopTable.getScene().getWindow());
            if (file == null) return;

            // Create PDF
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // --- Title ---
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.BLACK);
            Paragraph title = new Paragraph("Workshop: " + selectedWorkshop.getTitle(), titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            document.add(title);

            document.add(new Paragraph("Date: " + selectedWorkshop.getDate()));

            // --- Table setup ---
            PdfPTable table = new PdfPTable(4); // 4 columns
            table.setWidthPercentage(100);
            table.setSpacingBefore(5f); // small gap before table
            table.setSpacingAfter(5f);
            table.setWidths(new float[]{4f, 4f, 2f, 5f}); // Name, Email, Phone, Program
            table.setSplitRows(false); // prevent row splitting across pages

            // Header
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
            BaseColor headerColor = new BaseColor(52, 152, 219); // blue
            String[] headers = {"Name", "Email", "Phone", "Program"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, headerFont));
                cell.setBackgroundColor(headerColor);
                cell.setPadding(5f);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            // Body
            Font bodyFont = new Font(Font.FontFamily.HELVETICA, 10);
            boolean alternate = false;
            for (User u : participants) {
                BaseColor rowColor = alternate ? new BaseColor(230, 230, 230) : BaseColor.WHITE;
                alternate = !alternate;

                PdfPCell nameCell = new PdfPCell(new Paragraph(u.getUsername(), bodyFont));
                nameCell.setBackgroundColor(rowColor);
                nameCell.setPadding(5f);
                nameCell.setNoWrap(false); // prevent page break

                PdfPCell emailCell = new PdfPCell(new Paragraph(u.getEmail().trim(), bodyFont));
                emailCell.setBackgroundColor(rowColor);
                emailCell.setPadding(5f);
                emailCell.setNoWrap(false); // allow wrapping

                PdfPCell phoneCell = new PdfPCell(new Paragraph(u.getPhone(), bodyFont));
                phoneCell.setBackgroundColor(rowColor);
                phoneCell.setPadding(5f);
                phoneCell.setNoWrap(true); // prevent page break

                PdfPCell programCell = new PdfPCell(new Paragraph(u.getProgram().trim(), bodyFont));
                programCell.setBackgroundColor(rowColor);
                programCell.setPadding(5f);
                programCell.setNoWrap(false); // allow wrapping

                table.addCell(nameCell);
                table.addCell(emailCell);
                table.addCell(phoneCell);
                table.addCell(programCell);
            }

            document.add(table);
            document.close();

            messageLabel.setText("✅ PDF exported: " + file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("❌ Error exporting PDF.");
        }
    }
    
    private void handleMarkAsCompleted(Workshop selected) {
        if (selected == null) {
            showAlert("No Selection", "Please select a workshop first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Completion");
        confirm.setHeaderText("Mark Workshop as Completed?");
        confirm.setContentText("This will mark the workshop as completed and delete all related requests. Continue?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                WorkshopDAO.updateStatus(selected.getId(), "Completed");
                WorkshopRequestDAO.deleteRequestsByWorkshopId(selected.getId());
                loadWorkshops();
                showAlert("Workshop Completed", "The workshop has been marked as completed and related requests removed.");
            }
        });
    }
    
    private void addButtonToTable() {
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button completeBtn = new Button();

            {
                completeBtn.setStyle("-fx-font-weight: bold; -fx-cursor: hand;");
                completeBtn.setOnAction(e -> {
                    Workshop selectedWorkshop = getTableView().getItems().get(getIndex());
                    handleMarkAsCompleted(selectedWorkshop);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Workshop workshop = getTableView().getItems().get(getIndex());

                    if ("Completed".equalsIgnoreCase(workshop.getStatus())) {
                        // Gray and disabled when already completed
                        completeBtn.setText("✅ Completed");
                        completeBtn.setDisable(true);
                        completeBtn.setStyle(
                            "-fx-background-color: #bdc3c7; -fx-text-fill: #2c3e50; -fx-font-weight: bold;"
                        );
                    } else {
                        // Green and enabled when active
                        completeBtn.setText("Mark as Completed");
                        completeBtn.setDisable(false);
                        completeBtn.setStyle(
                            "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;"
                        );
                    }

                    setGraphic(completeBtn);
                }
            }
        });
    }

    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
    
    @FXML
    private void handleBack() {
        SceneSwitcher.switchScene("admin-dashboard.fxml", "Admin Dashboard");
    }
    public static void refreshWorkshops() {
        if (instance != null) {
            instance.loadWorkshops();
        }
    }

}
