package com.complaints.services;

import com.complaints.models.User;
import com.complaints.Enums.UserRole;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserManager implements Serializable {

    private List<User> users = new ArrayList<>();

    public UserManager() {
        // Default admin (only added when starting fresh)
        users.add(new User("Admin", "admin@system.com", "admin123", UserRole.ADMIN));
    }

    /* ------------ REGISTER USER ------------ */
    public void registerUser(String name, String email, String password) {
        // prevent duplicate email
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                System.out.println("❌ Email already registered!");
                return;
            }
        }

        users.add(new User(name, email, password, UserRole.USER));
        System.out.println("✅ User registered successfully!");
    }

    /* ------------ LOGIN FUNCTION ------------ */
    public User login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }

    /* ------------ SAVE USERS TO FILE ------------ */
    public void saveToFile(String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
        }
    }

    /* ------------ LOAD USERS FROM FILE ------------ */
    public void loadFromFile(String filename) throws IOException, ClassNotFoundException {
        File f = new File(filename);
        if (!f.exists()) return;  // first run

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            UserManager loaded = (UserManager) ois.readObject();
            this.users = loaded.users;

            // Ensure admin exists even if file gets corrupted
            boolean adminExists = users.stream().anyMatch(u -> u.getRole() == UserRole.ADMIN);
            if (!adminExists) {
                users.add(new User("Admin", "admin@system.com", "admin123", UserRole.ADMIN));
            }
        }
    }
}
