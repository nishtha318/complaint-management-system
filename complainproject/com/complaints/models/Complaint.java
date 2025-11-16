package com.complaints.models;

import com.complaints.Department;
import com.complaints.Enums.ComplaintStatus;
import java.io.Serializable;
import java.util.Date;

public abstract class Complaint implements Serializable {
    private static final long serialVersionUID = 1L;

    private String formattedId; // e.g., C001
    private User user;
    private String description;
    private ComplaintStatus status;
    private String responseText;
    private Date createdAt;

    private Department department; // <-- added here inside the class

    // Constructor
    public Complaint(String formattedId, User user, String description) {
        this.formattedId = formattedId;
        this.user = user;
        this.description = description;
        this.status = ComplaintStatus.OPEN;
        this.responseText = "";
        this.createdAt = new Date();
        this.department = null; // default, subclasses can set
    }

    // Getters and Setters
    public String getFormattedId() { return formattedId; }
    public User getUser() { return user; }
    public String getDescription() { return description; }
    public ComplaintStatus getStatus() { return status; }
    public String getResponseText() { return responseText; }
    public Date getCreatedAt() { return createdAt; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public void setStatus(ComplaintStatus s) { this.status = s; }
    public void setStatus(String statusStr) {
        if (statusStr == null) return;
        try {
            this.status = ComplaintStatus.valueOf(statusStr.toUpperCase().replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            // keep current status if invalid
        }
    }

    public void setResponseText(String text) { this.responseText = text; }

    // subclasses decide priority label
    public abstract String prioritize();
}
