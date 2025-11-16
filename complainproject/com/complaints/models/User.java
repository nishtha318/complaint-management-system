package com.complaints.models;

import com.complaints.Enums.UserRole;
import java.io.Serializable;

public class User implements Serializable {
    private String name;
    private String email;
    private String password;
    private UserRole role;

    public User(String name, String email, String password, UserRole role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }

    public boolean checkPassword(String pass) {
        return this.password.equals(pass);
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
