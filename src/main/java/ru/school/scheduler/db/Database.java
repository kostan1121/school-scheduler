package ru.school.scheduler.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

public final class Database {
    private static final Properties PROPERTIES = loadProperties();

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPERTIES.getProperty("db.url"),
                PROPERTIES.getProperty("db.user"),
                PROPERTIES.getProperty("db.password")
        );
    }

    public static void initializeSchema() throws SQLException, IOException {
        try (InputStream inputStream = Database.class.getResourceAsStream("/schema.sql")) {
            if (inputStream == null) {
                throw new IOException("Файл schema.sql не найден в ресурсах приложения.");
            }
            String script = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            String cleanedScript = script.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));

            try (Connection connection = getConnection();
                 Statement statement = connection.createStatement()) {
                for (String sql : cleanedScript.split(";")) {
                    String command = sql.trim();
                    if (!command.isEmpty()) {
                        statement.execute(command);
                    }
                }
            }
        }
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = Database.class.getResourceAsStream("/db.properties")) {
            if (inputStream == null) {
                throw new IllegalStateException("Файл db.properties не найден в ресурсах приложения.");
            }
            properties.load(inputStream);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось загрузить настройки подключения к MySQL.", exception);
        }
    }
}
