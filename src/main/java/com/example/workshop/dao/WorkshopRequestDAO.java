package com.example.workshop.dao;

import com.example.workshop.model.WorkshopRequest;
import com.example.workshop.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkshopRequestDAO {

    // Check if a student has already requested this workshop
    public static WorkshopRequest getRequest(int studentId, int workshopId) {
        String sql = "SELECT * FROM workshop_requests WHERE student_id = ? AND workshop_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, workshopId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new WorkshopRequest(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("workshop_id"),
                        rs.getString("status"),
                        rs.getTimestamp("request_date").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Add a new request
    public static boolean createRequest(WorkshopRequest request) {
        String sql = "INSERT INTO workshop_requests (student_id, workshop_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, request.getStudentId());
            stmt.setInt(2, request.getWorkshopId());
            stmt.setString(3, request.getStatus());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static List<WorkshopRequest> getAllRequests() {
        List<WorkshopRequest> list = new ArrayList<>();
        String sql = """
            SELECT wr.id, wr.student_id, wr.workshop_id, 
                   u.username AS student_name, 
                   w.title AS workshop_title,
                   wr.status, wr.request_date
            FROM workshop_requests wr
            JOIN users u ON wr.student_id = u.id
            JOIN workshops w ON wr.workshop_id = w.id
            ORDER BY wr.request_date DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                WorkshopRequest request = new WorkshopRequest(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("workshop_id"),
                        rs.getString("status"),
                        rs.getTimestamp("request_date").toLocalDateTime()
                );
                request.setStudentName(rs.getString("student_name"));
                request.setWorkshopTitle(rs.getString("workshop_title"));
                list.add(request);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    
    // Get all requests made by a specific student
    public static List<WorkshopRequest> getRequestsByStudent(int studentId) {
        List<WorkshopRequest> list = new ArrayList<>();
        String sql = """
            SELECT wr.id, wr.student_id, wr.workshop_id, 
                   w.title AS workshop_title, 
                   wr.status, wr.request_date
            FROM workshop_requests wr
            JOIN workshops w ON wr.workshop_id = w.id
            WHERE wr.student_id = ?
            ORDER BY wr.request_date DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                WorkshopRequest request = new WorkshopRequest(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("workshop_id"),
                        rs.getString("status"),
                        rs.getTimestamp("request_date").toLocalDateTime()
                );
                request.setWorkshopTitle(rs.getString("workshop_title"));
                list.add(request);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ✅ NEW: Update the request status (Approve / Reject)
    public static boolean updateRequestStatus(int requestId, String newStatus) {
        String sql = "UPDATE workshop_requests SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, requestId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public static boolean deleteRequest(int requestId) {
        String sql = "DELETE FROM workshop_requests WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requestId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0; // return true if a row was deleted

        } catch (SQLException e) {
            e.printStackTrace();
            return false; // failed
        }
    }
    
    public static int getApprovedRequestCountByWorkshop(int workshopId) {
        int count = 0;
        String query = "SELECT COUNT(*) FROM workshop_requests WHERE workshop_id = ? AND status = 'Approved'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, workshopId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                count = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }

    
    public static int getPendingRequestCount() {
        String sql = "SELECT COUNT(*) FROM workshop_requests WHERE status = 'Pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public static boolean resetRequest(int studentId, int workshopId) {
        String query = "DELETE FROM workshop_requests WHERE student_id = ? AND workshop_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, workshopId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

 // ✅ Approve and register a student's workshop request
    public static String registerStudent(int studentId, int workshopId) {
        String approveQuery = "UPDATE workshop_requests SET status = 'Approved' WHERE student_id = ? AND workshop_id = ?";
        String updateCapacityQuery = "UPDATE workshops SET capacity = capacity - 1 WHERE id = ? AND capacity > 0";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Begin transaction

            try (PreparedStatement approveStmt = conn.prepareStatement(approveQuery);
                 PreparedStatement updateCapStmt = conn.prepareStatement(updateCapacityQuery)) {

                // 1️⃣ Approve the student's request
                approveStmt.setInt(1, studentId);
                approveStmt.setInt(2, workshopId);
                int updated = approveStmt.executeUpdate();

                if (updated == 0) {
                    conn.rollback();
                    return "No matching request found or already approved.";
                }

                // 2️⃣ Update the workshop capacity
                updateCapStmt.setInt(1, workshopId);
                int capUpdated = updateCapStmt.executeUpdate();

                if (capUpdated == 0) {
                    conn.rollback();
                    return "Workshop is already full. Approval cancelled.";
                }

                conn.commit();
                return "Student successfully registered to the workshop.";

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return "Error while approving request.";
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database connection error.";
        }
    }
    
 // 🗑️ Soft delete instead of hard delete
    public static void softDeleteRequest(int requestId) {
        String query = "UPDATE workshop_requests SET is_deleted = TRUE WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, requestId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void deleteRequestsByWorkshopId(int workshopId) {
        String sql = "DELETE FROM workshop_requests WHERE workshop_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, workshopId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
