package com.complaints.models;

import com.complaints.Department;

public class BillingComplaint extends Complaint {

    public BillingComplaint(String id, User user, String description) {
        super("FIN-" +  id, user, description);
        this.setDepartment(Department.FINANCE);
    }

    @Override
    public String prioritize() {
        return "Medium"; // example
    }
}
