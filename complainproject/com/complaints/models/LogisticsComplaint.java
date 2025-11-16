package com.complaints.models;

import com.complaints.Department;

public class LogisticsComplaint extends Complaint {

    public LogisticsComplaint(String id, User user, String description) {
        super("LOG-" +  id, user, description);
        this.setDepartment(Department.LOGISTICS);
    }

    @Override
    public String prioritize() {
        return "Medium"; // example
    }
}
