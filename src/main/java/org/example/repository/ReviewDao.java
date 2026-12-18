package org.example.repository;

import org.example.model.Deal;
import org.example.model.Review;
import org.example.util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReviewDao {

    public long save(Long dealId, Long authorId, int rating, String text) throws SQLException {
        String sql = "INSERT INTO reviews (deal_id, author_id, rating, text) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, dealId);
            ps.setLong(2, authorId);
            ps.setInt(3, rating);
            ps.setString(4, text);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public List<Review> findByDeveloperId(Long developerId) throws SQLException {
        String sql = """
                SELECT r.id, r.rating, r.text, r.created_at, r.deal_id
                FROM reviews r
                JOIN deals d ON r.deal_id = d.id
                JOIN orders o ON d.order_id = o.id
                WHERE o.developer_id = ?
                ORDER BY r.created_at
                """;
        List<Review> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, developerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Deal dummyDeal = new Deal(rs.getLong("deal_id"), null, BigDecimal.ZERO);
                    Review review = new Review(
                            rs.getLong("id"),
                            dummyDeal,
                            null,
                            rs.getInt("rating"),
                            rs.getString("text")
                    );
                    result.add(review);
                }
            }
        }
        return result;
    }
}