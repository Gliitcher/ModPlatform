package org.example.model;

import org.example.interfaces.Identifiable;
import org.example.model.enums.EscrowStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Deal implements Identifiable {
    private Long id;
    private Order order;
    private BigDecimal amount;
    private EscrowStatus escrowStatus;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Deal(Long id, Order order, BigDecimal amount) {
        this.id = id;
        this.order = order;
        this.amount = amount;
        this.escrowStatus = EscrowStatus.HELD;
        this.createdAt = LocalDateTime.now();
    }

    public void releaseEscrow() {
        if (escrowStatus != EscrowStatus.HELD) {
            throw new IllegalStateException("Эскроу уже закрыт");
        }
        escrowStatus = EscrowStatus.RELEASED;
        completedAt = LocalDateTime.now();
    }

    public void refundEscrow() {
        if (escrowStatus != EscrowStatus.HELD) {
            throw new IllegalStateException("Эскроу уже закрыт");
        }
        escrowStatus = EscrowStatus.REFUNDED;
        completedAt = LocalDateTime.now();
    }

    public void holdEscrow() {
        this.escrowStatus = EscrowStatus.HELD;
    }

    @Override public Long getId() { return id; }
    public Order getOrder() { return order; }
    public BigDecimal getAmount() { return amount; }
    public EscrowStatus getEscrowStatus() { return escrowStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}