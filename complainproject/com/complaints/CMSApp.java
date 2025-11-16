package com.complaints;

import com.complaints.models.*;
import com.complaints.services.*;
import com.complaints.Enums.UserRole;

import java.io.IOException;
import java.util.Scanner;

public class CMSApp {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        UserManager userManager = new UserManager();
        ComplaintManager complaintManager = new ComplaintManager();

        // ---------------- LOAD FILES ----------------
        try {
            userManager.loadFromFile("users.dat");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("❌ Error loading users: " + e.getMessage());
        }

        try {
            complaintManager.loadFromFile("complaints.dat");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("❌ Error loading complaints: " + e.getMessage());
        }

        User loggedIn = null;

        // ---------------- LOGIN LOOP ----------------
        while (loggedIn == null) {
            System.out.println("============ Complaint System ============");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choice: ");

            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                System.out.print("Email: ");
                String email = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();

                loggedIn = userManager.login(email, pass);

                if (loggedIn == null) {
                    System.out.println("❌ Invalid credentials!");
                } else {
                    System.out.println("✅ Welcome " + loggedIn.getName());
                }
            } else if (ch == 2) {
                System.out.print("Name: ");
                String name = sc.nextLine();
                System.out.print("Email: ");
                String email = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();

                userManager.registerUser(name, email, pass);

                try {
                    userManager.saveToFile("users.dat");
                } catch (IOException e) {
                    System.out.println("❌ Error saving users: " + e.getMessage());
                }

                System.out.println("✅ Registration successful!");
            } else if (ch == 3) return;
        }

        // ---------------- ROLE-BASED MENUS ----------------
        if (loggedIn.getRole() == UserRole.ADMIN)
            adminMenu(loggedIn, complaintManager);
        else
            userMenu(loggedIn, complaintManager);

        // ---------------- SAVE FILES AT EXIT ----------------
        try {
            complaintManager.saveToFile("complaints.dat");
        } catch (IOException e) {
            System.out.println("❌ Error saving complaints: " + e.getMessage());
        }

        try {
            userManager.saveToFile("users.dat");
        } catch (IOException e) {
            System.out.println("❌ Error saving users: " + e.getMessage());
        }

        System.out.println("CMSApp terminated successfully.");
    }

    /* ---------------- USER MENU ---------------- */
    private static void userMenu(User loggedIn, ComplaintManager manager) {
        while (true) {
            System.out.println("\n============ USER MENU ============");
            System.out.println("1. Log Complaint");
            System.out.println("2. Check Status");
            System.out.println("3. Logout");
            System.out.print("Choice: ");

            String ch = sc.nextLine();

            switch (ch) {
                case "1": logComplaintFlow(loggedIn, manager); break;
                case "2": checkStatusFlow(manager); break;
                case "3": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void logComplaintFlow(User loggedIn, ComplaintManager manager) {
        System.out.println("\n--- Log Complaint ---");
        System.out.println("Choose type:");
        System.out.println("1. Technical Complaint");
        System.out.println("2. Billing Complaint");
        System.out.println("3. Service Complaint");
        System.out.println("4. Infrastructure Complaint");
        System.out.println("5. Logistics Complaint");

        String choice = sc.nextLine();
        System.out.print("Enter description: ");
        String desc = sc.nextLine();

        Complaint c;

        switch (choice) {
            case "1": c = new TechnicalComplaint(manager.generateNextID(), loggedIn, desc); break;
            case "2": c = new BillingComplaint(manager.generateNextID(), loggedIn, desc); break;
            case "3": c = new ServiceComplaint(manager.generateNextID(), loggedIn, desc); break;
            case "4": c = new InfrastructureComplaint(manager.generateNextID(), loggedIn, desc); break;
            case "5": c = new LogisticsComplaint(manager.generateNextID(), loggedIn, desc); break;
            default:
                System.out.println("❌ Invalid choice.");
                return;
        }

        manager.addComplaint(c);
        System.out.println("✅ Complaint Submitted! ID = " + c.getFormattedId());
        System.out.println("Assigned Department: " + c.getDepartment());
        prompt();
    }

    private static void checkStatusFlow(ComplaintManager manager) {
        System.out.print("\nEnter complaint ID: ");
        String id = sc.nextLine();

        Complaint c = manager.findByFormattedId(id);
        if (c == null) System.out.println("❌ No complaint found.");
        else System.out.println(manager.formatComplaintCard(c));

        prompt();
    }

    /* ---------------- ADMIN MENU ---------------- */
    private static void adminMenu(User loggedIn, ComplaintManager manager) {
        while (true) {
            System.out.println("\n============ ADMIN MENU ============");
            System.out.println("1. View All Complaints");
            System.out.println("2. View Open Complaints");
            System.out.println("3. Respond to Complaint");
            System.out.println("4. Change Status");
            System.out.println("5. View Complaints by Department");
            System.out.println("6. Logout");
            System.out.print("Choice: ");

            String ch = sc.nextLine();

            switch (ch) {
                case "1": manager.printAllComplaintsTable(); prompt(); break;
                case "2": manager.printOpenComplaintsTable(); prompt(); break;
                case "3": respondFlow(manager); break;
                case "4": changeStatusFlow(manager); break;
                case "5": filterByDepartment(manager); break;
                case "6": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void respondFlow(ComplaintManager manager) {
        System.out.print("Enter Complaint ID: ");
        String id = sc.nextLine();

        Complaint c = manager.findByFormattedId(id);
        if (c == null) {
            System.out.println("❌ Not found.");
            return;
        }

        System.out.println(manager.formatComplaintCard(c));
        System.out.print("Enter response: ");
        String r = sc.nextLine();

        manager.respondToComplaint(c, r);
        System.out.println("Response saved!");
        prompt();
    }

    private static void changeStatusFlow(ComplaintManager manager) {
        System.out.print("Enter Complaint ID: ");
        String id = sc.nextLine();

        Complaint c = manager.findByFormattedId(id);
        if (c == null) {
            System.out.println("❌ Not found.");
            return;
        }

        System.out.println("Current: " + c.getStatus());
        System.out.print("New status (Open / Closed): ");
        String s = sc.nextLine();

        manager.changeStatus(c, s);
        System.out.println("Updated!");
        prompt();
    }

    /* ---------------- FILTER BY DEPARTMENT ---------------- */
    private static void filterByDepartment(ComplaintManager manager) {
        System.out.println("\nSelect Department:");
        System.out.println("1. Technical");
        System.out.println("2. Billing");
        System.out.println("3. Service");
        System.out.println("4. Infrastructure");
        System.out.println("5. Logistics");

        int choice = Integer.parseInt(sc.nextLine());
        Department selected = null;

        switch (choice) {
            case 1: selected = Department.TECHNICAL; break;
            case 2: selected = Department.FINANCE; break;
            case 3: selected = Department.CUSTOMER_SERVICE; break;
            case 4: selected = Department.MAINTENANCE; break;
            case 5: selected = Department.LOGISTICS; break;
            default:
                System.out.println("❌ Invalid choice.");
                return;
        }

        System.out.println("\nComplaints in " + selected + " Department:");
        manager.printComplaintsByDepartment(selected);
        prompt();
    }

    private static void prompt() {
        System.out.println("\nPress Enter...");
        sc.nextLine();
    }
}
