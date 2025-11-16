package com.complaints.models;

import com.complaints.Department;

public class ServiceComplaint extends Complaint {

    public ServiceComplaint(String id, User user, String description) {
        super("SERV-" +  id, user, description);
        this.setDepartment(Department.CUSTOMER_SERVICE);
    }

    @Override
    public String prioritize() {
        return "Low"; // example
    }
}
