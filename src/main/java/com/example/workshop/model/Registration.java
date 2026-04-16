package com.example.workshop.model;

public class Registration {
    private int id;
    private int workshopId;
    private String workshopTitle;
    private String studentUsername;

    public Registration(int id, int workshopId, String workshopTitle, String studentUsername) {
        this.id = id;
        this.workshopId = workshopId;
        this.workshopTitle = workshopTitle;
        this.studentUsername = studentUsername;
    }

    public int getId() { return id; }
    public int getWorkshopId() { return workshopId; }
    public String getWorkshopTitle() { return workshopTitle; }
    public String getStudentUsername() { return studentUsername; }
}
