package org.example.model;

import org.example.interfaces.Identifiable;
import org.example.model.enums.Role;

import java.time.LocalDate;

public abstract class User implements Identifiable {
    protected Long id;
    protected String login;
    protected String passwordHash;
    protected String email;
    protected Role role;
    protected LocalDate registrationDate;

    public User(Long id, String login, String passwordHash,
                String email, Role role, LocalDate registrationDate) {
        this.id = id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.registrationDate = registrationDate;
    }

    @Override
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public LocalDate getRegistrationDate() { return registrationDate; }

    public abstract boolean hasAccess(String resource);
}