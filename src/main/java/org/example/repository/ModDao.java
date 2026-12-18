package org.example.repository;

import org.example.util.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ModDao {

    public long save(Long orderId, String fileLink, String version) throws SQLException {
        String sql = "INSERT INTO mods (order_id, file_link, version) VALUES (?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setString(2, fileLink);
            ps.setString(3, version);
            try (var rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
