package org.example.model;

import org.example.interfaces.Identifiable;
import org.example.model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Order implements Identifiable {
    private Long id;
    private Customer customer;
    private Developer developer;
    private String game;
    private String description;
    private BigDecimal budget;
    private LocalDate deadline;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order(Long id, Customer customer, String game, String description,
                 BigDecimal budget, LocalDate deadline) {
        if (customer == null) throw new IllegalArgumentException("Заказчик обязателен");
        if (game == null || game.isBlank()) throw new IllegalArgumentException("Игра обязательна");
        if (budget == null || budget.signum() <= 0) throw new IllegalArgumentException("Бюджет должен быть положительным");
        this.id = id;
        this.customer = customer;
        this.game = game;
        this.description = description;
        this.budget = budget;
        this.deadline = deadline;
        this.status = OrderStatus.CREATED;
        this.createdAt = LocalDateTime.now();
    }

    public void publish() {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Опубликовать можно только созданный заказ");
        }
        status = OrderStatus.PUBLISHED;
    }

    public void assignDeveloper(Developer developer) {
        if (status != OrderStatus.PUBLISHED) {
            throw new IllegalStateException("Назначить исполнителя можно только для опубликованного заказа");
        }
        this.developer = developer;
        this.status = OrderStatus.IN_PROGRESS;
    }

    public void deliver() {
        if (status != OrderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Доставить мод можно только по заказу в работе");
        }
        status = OrderStatus.DELIVERED;
    }

    public void accept() {
        if (status != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Принять можно только доставленный результат");
        }
        status = OrderStatus.ACCEPTED;
    }

    public void complete() {
        if (status != OrderStatus.ACCEPTED) {
            throw new IllegalStateException("Завершить можно только принятый заказ");
        }
        status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Нельзя отменить завершённый заказ");
        }
        status = OrderStatus.CANCELLED;
    }

    @Override public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Developer getDeveloper() { return developer; }
    public String getGame() { return game; }
    public String getDescription() { return description; }
    public BigDecimal getBudget() { return budget; }
    public LocalDate getDeadline() { return deadline; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setDeveloper(Developer developer) { this.developer = developer; }
}