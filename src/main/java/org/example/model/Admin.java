package org.example.model;

import org.example.model.enums.Role;

import java.time.LocalDate;

public class Admin extends User {
    private int accessLevel;

    public Admin(Long id, String login, String passwordHash,
                 String email, LocalDate registrationDate, int accessLevel) {
        super(id, login, passwordHash, email, Role.ADMIN, registrationDate);
        this.accessLevel = accessLevel;
    }

    @Override
    public boolean hasAccess(String resource) {
        return accessLevel >= 5 || resource.startsWith("admin:");
    }

    public int getAccessLevel() { return accessLevel; }
    public void setAccessLevel(int accessLevel) { this.accessLevel = accessLevel; }
}