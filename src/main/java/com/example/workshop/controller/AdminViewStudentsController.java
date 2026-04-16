package com.example.workshop.controller;

import com.example.workshop.model.User;
import com.example.workshop.util.DatabaseConnection;
import com.example.workshop.util.SceneSwitcher;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class AdminViewStudentsController {

    @FXML private TableView<User> studentsTable;
    @FXML private TableColumn<User, Integer> colNumber;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, Void> colAction; // NEW column for actions

    private ObservableList<User> studentsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Bind table columns to User fields
    	colNumber.setCellValueFactory(col -> new javafx.beans.property.ReadOnlyObjectWrapper<>(studentsTable.getItems().indexOf(col.getValue()) + 1));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        // Add action buttons
        addButtonToTable();

        // Load data
        loadStudents();
        colNumber.setSortable(false);
    }

    private void loadStudents() {
        studentsList.clear();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT id, username, password, role, phone, email, program " +
                 "FROM users WHERE role <> 'admin'"
             )) {

            while (rs.next()) {
                studentsList.add(new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("program")
                ));
            }
            studentsTable.setItems(studentsList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== Add "View Profile" Button per Row =====
    private void addButtonToTable() {
        colAction.setCellFactory(col -> new TableCell<User, Void>() {
            private final Button btn = new Button("View Profile");

            {
                btn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleViewProfile(user); // call unified method
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    // ✅ Unified method to open profile
    private void handleViewProfile(User user) {
        if (user != null) {
            SceneSwitcher.switchSceneWithData("view-student-profile.fxml", "Student Profile",
                controller -> {
                    if (controller instanceof ViewStudentProfileController profileController) {
                        profileController.setUser(user);
                    }
                }
            );
        }
    }
    
    @FXML
    private void handleBackButton() {
        SceneSwitcher.switchScene("admin-dashboard.fxml", "Admin Dashboard");
    }
}
