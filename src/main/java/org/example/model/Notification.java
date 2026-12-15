package org.example.model;

import org.example.interfaces.Identifiable;

import java.time.LocalDateTime;

public class Notification implements Identifiable {
    private Long id;
    private User user;
    private String text;
    private boolean read;
    private LocalDateTime createdAt;

    public Notification(Long id, User user, String text) {
        this.id = id;
        this.user = user;
        this.text = text;
        this.read = false;
        this.createdAt = LocalDateTime.now();
    }

    public void markAsRead() { this.read = true; }

    @Override public Long getId() { return id; }
    public User getUser() { return user; }
    public String getText() { return text; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}