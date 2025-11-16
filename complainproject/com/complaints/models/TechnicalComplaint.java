package com.complaints.models;

import com.complaints.Department;

public class TechnicalComplaint extends Complaint {

    public TechnicalComplaint(String id, User user, String description) {
        super("TECH-" + id, user, description); // just concatenate the string ID
        this.setDepartment(Department.TECHNICAL);
    }

    @Override
    public String prioritize() {
        return "High"; // or any logic you want
    }
}
