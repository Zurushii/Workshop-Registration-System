package com.example.workshop.dao;

import com.example.workshop.model.User;
import com.example.workshop.model.Workshop;
import com.example.workshop.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkshopDAO {

    // Fetch all workshops from database
	public static List<Workshop> getAllWorkshops() {
	    List<Workshop> workshops = new ArrayList<>();
	    String query = """
	        SELECT w.*, 
	               COUNT(CASE WHEN wr.status = 'Approved' THEN 1 END) AS approved_count
	        FROM workshops w
	        LEFT JOIN workshop_requests wr ON w.id = wr.workshop_id
	        GROUP BY w.id
	    """;

	    try (Connection conn = DatabaseConnection.getConnection();
	            PreparedStatement stmt = conn.prepareStatement(query);
	            ResultSet rs = stmt.executeQuery()) {

	           while (rs.next()) {
	               Workshop workshop = new Workshop(
	                   rs.getInt("id"),
	                   rs.getString("title"),
	                   rs.getString("description"),
	                   rs.getDate("date").toLocalDate(),
	                   rs.getTime("time").toLocalTime(),
	                   rs.getString("location"),
	                   rs.getInt("approved_count"),       // current approved count
	                   rs.getInt("total_capacity"),       // total capacity
	                   rs.getString("status")             // status (Active, Completed, Cancelled)
	               );
	               workshops.add(workshop);
	           }

	       } catch (SQLException e) {
	           e.printStackTrace();
	       }

	       return workshops;
	   }

    // Delete a workshop
    public static boolean deleteWorkshop(int workshopId) {
        String query = "DELETE FROM workshops WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, workshopId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Insert a new workshop
    public static boolean insertWorkshop(Workshop workshop) {
    	String query = "INSERT INTO workshops (title, description, date, time, location, capacity, total_capacity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, workshop.getTitle());
            stmt.setString(2, workshop.getDescription());
            stmt.setDate(3, java.sql.Date.valueOf(workshop.getDate()));
            stmt.setTime(4, java.sql.Time.valueOf(workshop.getTime()));
            stmt.setString(5, workshop.getLocation());
            stmt.setInt(6, workshop.getCapacity());      // initial remaining capacity
            stmt.setInt(7, workshop.getTotalCapacity()); // total capacity
            stmt.setString(8, workshop.getStatus() != null ? workshop.getStatus() : "Active");
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Update existing workshop
    public static boolean updateWorkshop(Workshop workshop) {
        String query = "UPDATE workshops SET title=?, description=?, date=?, time=?, location=?, total_capacity=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, workshop.getTitle());
            stmt.setString(2, workshop.getDescription());
            stmt.setDate(3, java.sql.Date.valueOf(workshop.getDate()));
            stmt.setTime(4, java.sql.Time.valueOf(workshop.getTime()));
            stmt.setString(5, workshop.getLocation());
            stmt.setInt(6, workshop.getTotalCapacity());
            stmt.setInt(7, workshop.getId());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get number of approved requests for a workshop (used for capacity display)
    public static int getApprovedRequestCountByWorkshop(int workshopId) {
        String query = "SELECT COUNT(*) FROM workshop_requests WHERE workshop_id = ? AND status = 'Approved'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, workshopId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1); // number of approved requests
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public List<User> getApprovedParticipantsByWorkshopId(int workshopId) {
        List<User> participants = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.email, u.phone, u.program "
                   + "FROM users u "
                   + "JOIN workshop_requests wr ON u.id = wr.student_id "
                   + "WHERE wr.workshop_id = ? AND wr.status = 'approved'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, workshopId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("phone"));
                user.setProgram(rs.getString("program"));
                participants.add(user);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return participants;
    }
    
    public static void updateStatus(int workshopId, String newStatus) {
        String sql = "UPDATE workshops SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, workshopId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Check if workshop has available slots
    public static boolean hasAvailableCapacity(int workshopId) {
        int approvedCount = getApprovedRequestCountByWorkshop(workshopId);
        String sql = "SELECT total_capacity FROM workshops WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, workshopId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int totalCapacity = rs.getInt("total_capacity");
                return approvedCount < totalCapacity;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }




    // Check if any approved requests exist for a workshop (used before deleting)
    public static boolean hasRegistrations(int workshopId) {
        return getApprovedRequestCountByWorkshop(workshopId) > 0;
    }

}
