package com.complaints.services;

import com.complaints.models.*;
import com.complaints.Enums.ComplaintStatus;
import com.complaints.Department; // <--- import Department
import java.io.*;
import java.util.*;

public class ComplaintManager implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Complaint> complaints = new ArrayList<>();
    private int counter = 1;

    /* ---------------- ADD / FIND ---------------- */
    public void addComplaint(Complaint c) {
        complaints.add(c);
    }

    public Complaint findByFormattedId(String id) {
        for (Complaint c : complaints)
            if (c.getFormattedId().equalsIgnoreCase(id))
                return c;
        return null;
    }

    public String generateNextID() {
        String id = String.format("C%03d", counter);
        counter++;
        return id;
    }

    public void respondToComplaint(Complaint c, String responseText) {
        c.setResponseText(responseText);
    }

    public void changeStatus(Complaint c, String status) {
        if ("Open".equalsIgnoreCase(status))
            c.setStatus(ComplaintStatus.OPEN);
        else if ("Closed".equalsIgnoreCase(status))
            c.setStatus(ComplaintStatus.CLOSED);
    }

    /* ---------------- DEPARTMENT FILTER ---------------- */
    public void printComplaintsByDepartment(Department dept) {
        List<Complaint> filtered = new ArrayList<>();
        for (Complaint c : complaints) {
            if (c.getDepartment() == dept) {
                filtered.add(c);
            }
        }

        if (filtered.isEmpty()) {
            System.out.println("No complaints found for department: " + dept);
        } else {
            printComplaintTable(filtered);
        }
    }

    /* ---------------- TABLE PRINTING ---------------- */
    private void printComplaintTable(List<Complaint> list) {
        if (list.isEmpty()) {
            System.out.println("No complaints found.");
            return;
        }

        String format = "| %-12s | %-20s | %-20s | %-12s | %-10s | %-30s |%n";
        String line = "+--------------+----------------------+----------------------+--------------+------------+--------------------------------+";

        System.out.println(line);
        System.out.format(format, "ID", "Type", "User", "Status", "Priority", "Response");
        System.out.println(line);

        for (Complaint c : list) {
            String user = truncate(c.getUser().toString(), 20);
            String resp = truncate(c.getResponseText().isEmpty() ? "-" : c.getResponseText(), 30);
            String type = truncate(c.getClass().getSimpleName(), 20);

            System.out.format(format,
                    c.getFormattedId(), type, user, c.getStatus(),
                    c.prioritize(), resp);
        }
        System.out.println(line);
    }

    public void printAllComplaintsTable() {
        printComplaintTable(complaints);
    }

    public void printOpenComplaintsTable() {
        List<Complaint> open = new ArrayList<>();
        for (Complaint c : complaints)
            if (c.getStatus() == ComplaintStatus.OPEN)
                open.add(c);
        printComplaintTable(open);
    }

    public String formatComplaintCard(Complaint c) {
        return "\n--------------------------------------------------\n" +
                "ID         : " + c.getFormattedId() + "\n" +
                "Type       : " + c.getClass().getSimpleName() + "\n" +
                "Department : " + c.getDepartment() + "\n" +
                "User       : " + c.getUser() + "\n" +
                "Desc       : " + c.getDescription() + "\n" +
                "Status     : " + c.getStatus() + "\n" +
                "Priority   : " + c.prioritize() + "\n" +
                "Response   : " + (c.getResponseText().isEmpty() ? "No response yet" : c.getResponseText()) + "\n" +
                "Created    : " + c.getCreatedAt() + "\n" +
                "--------------------------------------------------\n";
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    /* ---------------- FILE I/O ---------------- */
    public void saveToFile(String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
        }
    }

    public void loadFromFile(String filename) throws IOException, ClassNotFoundException {
        File f = new File(filename);
        if (!f.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            ComplaintManager loaded = (ComplaintManager) ois.readObject();
            this.complaints = loaded.complaints;

            // Update counter based on numeric part of IDs
            int max = 0;
            for (Complaint c : complaints) {
                String numeric = c.getFormattedId().replaceAll("\\D+", ""); // remove all non-digits
                int num = numeric.isEmpty() ? 0 : Integer.parseInt(numeric);
                max = Math.max(max, num);
            }
            this.counter = max + 1;
        }
    }
}
