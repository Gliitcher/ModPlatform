package org.example.model;

import org.example.interfaces.Identifiable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Response implements Identifiable {
    private Long id;
    private Order order;
    private Developer developer;
    private String message;
    private BigDecimal proposedPrice;
    private LocalDateTime createdAt;

    public Response(Long id, Order order, Developer developer,
                    String message, BigDecimal proposedPrice) {
        this.id = id;
        this.order = order;
        this.developer = developer;
        this.message = message;
        this.proposedPrice = proposedPrice;
        this.createdAt = LocalDateTime.now();
    }

    @Override public Long getId() { return id; }
    public Order getOrder() { return order; }
    public Developer getDeveloper() { return developer; }
    public String getMessage() { return message; }
    public BigDecimal getProposedPrice() { return proposedPrice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}