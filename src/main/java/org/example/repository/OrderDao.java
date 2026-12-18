package org.example.repository;

import org.example.model.Customer;
import org.example.model.Developer;
import org.example.model.Order;
import org.example.model.enums.OrderStatus;
import org.example.util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDao {

    public Order save(Order order) throws SQLException {
        String sql = """
            INSERT INTO orders (customer_id, developer_id, game, description, budget, deadline, status)
            VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id
            """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getCustomer().getId());
            if (order.getDeveloper() != null) {
                ps.setLong(2, order.getDeveloper().getId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            ps.setString(3, order.getGame());
            ps.setString(4, order.getDescription());
            ps.setBigDecimal(5, order.getBudget());
            ps.setObject(6, order.getDeadline());
            ps.setString(7, order.getStatus().name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long id = rs.getLong(1);
                return findById(id).orElseThrow();
            }
        }
    }

    public Optional<Order> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(mapOrder(conn, rs));
            }
        }
    }

    private final UserDao userDao = new UserDao();

    private Order mapOrder(Connection conn, ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        long customerId = rs.getLong("customer_id");
        Long developerId = rs.getObject("developer_id", Long.class);
        String game = rs.getString("game");
        String description = rs.getString("description");
        BigDecimal budget = rs.getBigDecimal("budget");
        LocalDate deadline = rs.getObject("deadline", LocalDate.class);
        OrderStatus status = OrderStatus.valueOf(rs.getString("status"));
        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

        Customer customer = (Customer) userDao.findById(customerId).orElseThrow();
        Developer developer = developerId == null ? null
                : (Developer) userDao.findById(developerId).orElseThrow();

        Order order = new Order(id, customer, game, description, budget, deadline);
        order.setDeveloper(developer);
        order.setStatus(status);
        order.setCreatedAt(createdAt);
        return order;
    }

    public List<Order> findAll() throws SQLException {
        List<Order> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM orders ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                findById(rs.getLong("id")).ifPresent(result::add);
            }
        }
        return result;
    }

    public void assignDeveloper(Long orderId, Long developerId) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE orders SET developer_id = ?, status = 'IN_PROGRESS' WHERE id = ?")) {
            ps.setLong(1, developerId);
            ps.setLong(2, orderId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(Long orderId, OrderStatus status) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, orderId);
            ps.executeUpdate();
        }
    }
}
