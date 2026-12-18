package org.example.util;

import org.example.model.Deal;
import org.example.model.Order;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class TransactionManager {

    @FunctionalInterface
    public interface SqlFunction<T> {
        T apply(Connection conn) throws SQLException;
    }

    private TransactionManager() {}

    public static <T> T inTransaction(SqlFunction<T> action) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = action.apply(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Deal createDeal(Order order, BigDecimal amount) throws SQLException {
        return TransactionManager.inTransaction(conn -> {
            long dealId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO deals (order_id, amount, escrow_status) VALUES (?, ?, 'HELD') RETURNING id")) {
                ps.setLong(1, order.getId());
                ps.setBigDecimal(2, amount);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    dealId = rs.getLong(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE orders SET status = 'IN_PROGRESS', developer_id = ? WHERE id = ?")) {
                ps.setLong(1, order.getDeveloper().getId());
                ps.setLong(2, order.getId());
                ps.executeUpdate();
            }
            return new Deal(dealId, order, amount);
        });
    }
}