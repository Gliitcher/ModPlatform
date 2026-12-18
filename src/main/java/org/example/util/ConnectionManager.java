package org.example.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionManager {
    private static final HikariDataSource DATA_SOURCE;

    static {
        try (InputStream in = ConnectionManager.class
                .getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in == null) {
                throw new IllegalStateException("db.properties не найден в classpath");
            }
            props.load(in);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.user"));
            config.setPassword(props.getProperty("db.password"));
            config.setMaximumPoolSize(10);
            config.setConnectionTimeout(5_000);
            DATA_SOURCE = new HikariDataSource(config);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConnectionManager() {}

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }
}