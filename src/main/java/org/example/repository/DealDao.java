package org.example.repository;

import org.example.model.Deal;
import org.example.model.Order;
import org.example.util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class DealDao {

    public Deal create(Order order, BigDecimal amount) throws SQLException {
        String sql = "INSERT INTO deals (order_id, amount, escrow_status) VALUES (?, ?, 'HELD') RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getId());
            ps.setBigDecimal(2, amount);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long id = rs.getLong(1);
                return new Deal(id, order, amount);
            }
        }
    }

    public Optional<Deal> findByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT id, order_id, amount, escrow_status FROM deals WHERE order_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Deal deal = new Deal(rs.getLong("id"), null, rs.getBigDecimal("amount"));
                return Optional.of(deal);
            }
        }
    }

    public void releaseEscrow(Long dealId) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE deals SET escrow_status = 'RELEASED', completed_at = NOW() WHERE id = ?")) {
            ps.setLong(1, dealId);
            ps.executeUpdate();
        }
    }
}