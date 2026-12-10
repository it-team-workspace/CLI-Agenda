package com.cliagenda.common.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection() {
        Properties props = loadProperties();
        url = getSetting("DB_URL", props, "db.url");
        user = getSetting("DB_USER", props, "db.user");
        password = getSetting("DB_PASSWORD", props, "db.password");
    }

    public static DatabaseConnection getInstance() {
        if (instance == null)
            instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private Properties loadProperties() {
        Properties props = new Properties();

        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (input != null) props.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read database.properties", e);
        }
        return props;
    }

    private String getSetting(String envVar, Properties props, String key) {
        String value = System.getenv(envVar);

        if (value == null || value.isBlank())
            value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing database setting: " + envVar + " or " + key);
        }
        return value;
    }
}