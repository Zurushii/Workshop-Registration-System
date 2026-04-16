package com.example.workshop.dao;

import com.example.workshop.model.Registration;
import com.example.workshop.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDAO {

    // Get total number of registrations in the system
    public static int getTotalRegistrations() {
        String query = "SELECT COUNT(*) FROM registrations";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public static List<Registration> getAllRegistrations() {
        List<Registration> list = new ArrayList<>();
        String query = """
        	    SELECT r.id AS reg_id, r.workshop_id, w.title AS workshop_title, u.username AS student_username
        	    FROM registrations r
        	    INNER JOIN workshops w ON r.workshop_id = w.id
        	    INNER JOIN users u ON r.student_id = u.id
        	    ORDER BY r.id DESC
        	""";


        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

        	while (rs.next()) {
        	    list.add(new Registration(
        	            rs.getInt("reg_id"),
        	            rs.getInt("workshop_id"),
        	            rs.getString("workshop_title"),
        	            rs.getString("student_username")
        	    ));
        	}

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean deleteRegistration(int registrationId, int workshopId) {
        String deleteQuery = "DELETE FROM registrations WHERE id = ?";
        String updateCapacity = "UPDATE workshops SET capacity = capacity + 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Step 1: Delete registration
            try (PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
                stmt.setInt(1, registrationId);
                int rows = stmt.executeUpdate();

                if (rows > 0) {
                    // Step 2: Restore capacity
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateCapacity)) {
                        updateStmt.setInt(1, workshopId);
                        updateStmt.executeUpdate();
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
 // Get all workshop IDs that belong to a specific student
    public static List<Integer> getWorkshopIdsByStudentId(int studentId) {
        List<Integer> workshopIds = new ArrayList<>();
        String query = "SELECT workshop_id FROM registrations WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                workshopIds.add(rs.getInt("workshop_id"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return workshopIds;
    }

    public static boolean addRegistration(int studentId, int workshopId) {
        String insertQuery = "INSERT INTO registrations (student_id, workshop_id) VALUES (?, ?)";
        String updateCapacity = "UPDATE workshops SET capacity = capacity + 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Step 1: Insert registration
            try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, workshopId);
                int rows = stmt.executeUpdate();

                if (rows > 0) {
                    // Step 2: Update workshop capacity
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateCapacity)) {
                        updateStmt.setInt(1, workshopId);
                        updateStmt.executeUpdate();
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

}
