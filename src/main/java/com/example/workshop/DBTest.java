package com.example.workshop;

import com.example.workshop.util.DatabaseConnection;
import java.sql.Connection;

public class DBTest {
    public static void main(String[] args) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn != null) {
            System.out.println("🎉 Database connection is working!");
        }
        DatabaseConnection.closeConnection();
    }
}
