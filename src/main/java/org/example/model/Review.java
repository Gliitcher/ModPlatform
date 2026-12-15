package org.example.model;

import org.example.interfaces.Identifiable;

import java.time.LocalDateTime;

public class Review implements Identifiable {
    private Long id;
    private Deal deal;
    private User author;
    private int rating;
    private String text;
    private LocalDateTime createdAt;

    public Review(Long id, Deal deal, User author, int rating, String text) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5");
        }
        this.id = id;
        this.deal = deal;
        this.author = author;
        this.rating = rating;
        this.text = text;
        this.createdAt = LocalDateTime.now();
    }

    @Override public Long getId() { return id; }
    public Deal getDeal() { return deal; }
    public User getAuthor() { return author; }
    public int getRating() { return rating; }
    public String getText() { return text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}