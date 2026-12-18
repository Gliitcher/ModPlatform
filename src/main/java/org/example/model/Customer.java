package org.example.model;

import org.example.interfaces.RatingCalculable;
import org.example.model.enums.Role;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Customer extends User implements RatingCalculable {
    private double rating;
    private BigDecimal balance;

    public Customer(Long id, String login, String passwordHash,
                    String email, LocalDate registrationDate) {
        super(id, login, passwordHash, email, Role.CUSTOMER, registrationDate);
        this.rating = 0.0;
        this.balance = BigDecimal.ZERO;
    }

    @Override
    public double calculateRating() { return rating; }

    @Override
    public boolean hasAccess(String resource) {
        return "order:create".equals(resource) || "order:view".equals(resource);
    }

    public void replenishBalance(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }
        this.balance = this.balance.add(amount);
    }

    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public BigDecimal getBalance() { return balance; }
}