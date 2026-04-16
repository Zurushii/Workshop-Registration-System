package com.example.workshop.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Workshop {
    private int id;
    private String title;
    private String description;
    private LocalDate date;
    private LocalTime time;
    private String location;
    private int capacity;
    private int totalCapacity;
    private String status;
    private String requestStatus;

    // Constructor
    public Workshop(int id, String title, String description, LocalDate date, LocalTime time, 
                    String location, int capacity, int totalCapacity, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.capacity = capacity;
        this.totalCapacity = totalCapacity;
        this.status = status; // ✅ use the provided value instead of forcing "Active"
    }
    
 // Constructor without status (defaults to Active)
    public Workshop(int id, String title, String description, LocalDate date, LocalTime time, 
                    String location, int capacity, int totalCapacity) {
        this(id, title, description, date, time, location, capacity, totalCapacity, "Active");
    }


    // Getters & Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getCapacity() {
        return capacity;
    }
    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public int getTotalCapacity() {
        return totalCapacity;
    }
    
    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }
    
    @Override
    public String toString() {
        return title + " (" + date + " " + time + ")";
    }
}
