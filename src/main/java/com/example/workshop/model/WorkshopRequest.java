package com.example.workshop.model;

import java.time.LocalDateTime;

public class WorkshopRequest {
    private int id;
    private int studentId;
    private int workshopId;
    private String status;
    private LocalDateTime requestDate;
    
    private String studentName;
    private String workshopTitle;

    public WorkshopRequest(int id, int studentId, int workshopId, String status, LocalDateTime requestDate) {
        this.id = id;
        this.studentId = studentId;
        this.workshopId = workshopId;
        this.status = status;
        this.requestDate = requestDate;
    }

    public WorkshopRequest(int studentId, int workshopId, String status) {
        this.studentId = studentId;
        this.workshopId = workshopId;
        this.status = status;
    }

    // Getters and setters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getWorkshopId() { return workshopId; }
    public String getStatus() { return status; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getWorkshopTitle() {
        return workshopTitle;
    }

    public void setWorkshopTitle(String workshopTitle) {
        this.workshopTitle = workshopTitle;
    }
 
    public void setStatus(String status) { this.status = status; }
}