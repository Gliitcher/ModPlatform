package org.example.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionManager {
    private static volatile HikariDataSource dataSource = initFromProperties();

    private static HikariDataSource initFromProperties() {
        try (InputStream in = ConnectionManager.class
                .getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in != null) props.load(in);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url", "jdbc:postgresql://localhost:5432/modplatform"));
            config.setUsername(props.getProperty("db.user", "postgres"));
            config.setPassword(props.getProperty("db.password", "postgres"));
            config.setMaximumPoolSize(10);
            config.setConnectionTimeout(5_000);
            return new HikariDataSource(config);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConnectionManager() {}

    /** Используется только тестами. */
    public static void overrideDataSource(String url, String user, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(5);
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}