package com.airline.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Reads database settings from config.properties and opens connections. */
public final class DatabaseConnection {
    private static final Path CONFIG_FILE = Path.of("config.properties");
    private static Properties settings;

    private DatabaseConnection() {
    }

    public static Connection open() throws SQLException {
        Properties config = settings();
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"));
    }

    private static synchronized Properties settings() {
        if (settings == null) {
            Properties loaded = new Properties();
            try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                loaded.load(in);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "config.properties not found. Copy config.properties.example to config.properties.", e);
            }
            settings = loaded;
        }
        return settings;
    }
}
