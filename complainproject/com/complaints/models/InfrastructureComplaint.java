package com.complaints.models;

import com.complaints.Department;

public class InfrastructureComplaint extends Complaint {

    public InfrastructureComplaint(String id, User user, String description) {
        super("MAIN-" +  id, user, description);
        this.setDepartment(Department.MAINTENANCE);
    }

    @Override
    public String prioritize() {
        return "High"; // example
    }
}
