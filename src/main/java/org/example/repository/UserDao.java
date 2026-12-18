package org.example.repository;

import org.example.model.*;
import org.example.model.enums.Role;
import org.example.util.ConnectionManager;
import org.example.util.TransactionManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class UserDao {

    public User save(User user) throws SQLException {
        return TransactionManager.inTransaction(conn -> {
            String insertUser = """
                INSERT INTO users (login, password_hash, email, role, registration_date)
                VALUES (?, ?, ?, ?, ?) RETURNING id
                """;
            long id;
            try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
                ps.setString(1, user.getLogin());
                ps.setString(2, user.getPasswordHash());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getRole().name());
                ps.setObject(5, user.getRegistrationDate());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getLong(1);
                }
            }
            user.setId(id);

            if (user instanceof Customer c) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO customers (user_id, rating, balance) VALUES (?, ?, ?)")) {
                    ps.setLong(1, id);
                    ps.setDouble(2, c.getRating());
                    ps.setBigDecimal(3, c.getBalance());
                    ps.executeUpdate();
                }
            } else if (user instanceof Developer d) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO developers (user_id, rating, specialization, portfolio, rate) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setLong(1, id);
                    ps.setDouble(2, d.getRating());
                    ps.setString(3, d.getSpecialization());
                    ps.setString(4, d.getPortfolio());
                    ps.setBigDecimal(5, d.getRate());
                    ps.executeUpdate();
                }
                for (Skill skill : d.getSkills()) {
                    long skillId = findOrCreateSkill(conn, skill.getName());
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO developer_skills (developer_id, skill_id, level) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")) {
                        ps.setLong(1, id);
                        ps.setLong(2, skillId);
                        ps.setInt(3, 1);
                        ps.executeUpdate();
                    }
                }
            } else if (user instanceof Admin a) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO admins (user_id, access_level) VALUES (?, ?)")) {
                    ps.setLong(1, id);
                    ps.setInt(2, a.getAccessLevel());
                    ps.executeUpdate();
                }
            }
            return user;
        });
    }

    public Optional<User> findById(Long id) throws SQLException {
        String sql = "SELECT id, login, password_hash, email, role, registration_date FROM users WHERE id = ?";
        try (Connection conn = ConnectionManagerHolder.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                User user = mapUser(conn, rs);
                return Optional.of(user);
            }
        }
    }

    private User mapUser(Connection conn, ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String login = rs.getString("login");
        String hash = rs.getString("password_hash");
        String email = rs.getString("email");
        Role role = Role.valueOf(rs.getString("role"));
        LocalDate reg = rs.getObject("registration_date", LocalDate.class);

        return switch (role) {
            case CUSTOMER -> loadCustomer(conn, id, login, hash, email, reg);
            case DEVELOPER -> loadDeveloper(conn, id, login, hash, email, reg);
            case ADMIN -> loadAdmin(conn, id, login, hash, email, reg);
        };
    }

    private Customer loadCustomer(Connection conn, long id, String login, String hash,
                                  String email, LocalDate reg) throws SQLException {
        Customer c = new Customer(id, login, hash, email, reg);
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT rating, balance FROM customers WHERE user_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.setRating(rs.getDouble("rating"));
                    // баланс можно добавить сеттером или методом replenishBalance
                }
            }
        }
        return c;
    }

    private Developer loadDeveloper(Connection conn, long id, String login, String hash,
                                    String email, LocalDate reg) throws SQLException {
        Developer d = new Developer(id, login, hash, email, reg);
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT rating, specialization, portfolio, rate FROM developers WHERE user_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    d.setRating(rs.getDouble("rating"));
                    d.setSpecialization(rs.getString("specialization"));
                    d.setPortfolio(rs.getString("portfolio"));
                    d.setRate(rs.getBigDecimal("rate"));
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT s.id, s.name FROM skills s
                JOIN developer_skills ds ON ds.skill_id = s.id
                WHERE ds.developer_id = ?
                """)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.addSkill(new Skill(rs.getLong("id"), rs.getString("name")));
                }
            }
        }
        return d;
    }

    private Admin loadAdmin(Connection conn, long id, String login, String hash,
                            String email, LocalDate reg) throws SQLException {
        int level = 0;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT access_level FROM admins WHERE user_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) level = rs.getInt("access_level");
            }
        }
        return new Admin(id, login, hash, email, reg, level);
    }

    private long findOrCreateSkill(Connection conn, String name) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM skills WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("id");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO skills (name) VALUES (?) RETURNING id")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    // Вспомогательный холдер, чтобы не дублировать try-with-resources в findById
    private static final class ConnectionManagerHolder {
        static Connection get() throws SQLException {
            return org.example.util.ConnectionManager.getConnection();
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM users ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                findById(rs.getLong("id")).ifPresent(result::add);
            }
        }
        return result;
    }

    public void updateDeveloperRating(Long developerId, double rating) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE developers SET rating = ? WHERE user_id = ?")) {
            ps.setDouble(1, rating);
            ps.setLong(2, developerId);
            ps.executeUpdate();
        }
    }
}