package ru.school.scheduler.dao;

import ru.school.scheduler.db.Database;
import ru.school.scheduler.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDao {
    public List<Subject> findAll() throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT id, name, required_hours FROM subjects ORDER BY name";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                subjects.add(map(resultSet));
            }
        }
        return subjects;
    }

    public Subject findById(int id) throws SQLException {
        String sql = "SELECT id, name, required_hours FROM subjects WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public void create(Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (name, required_hours) VALUES (?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subject.getName());
            statement.setInt(2, subject.getRequiredHours());
            statement.executeUpdate();
        }
    }

    public void update(Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET name = ?, required_hours = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subject.getName());
            statement.setInt(2, subject.getRequiredHours());
            statement.setInt(3, subject.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM subjects WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Subject map(ResultSet resultSet) throws SQLException {
        return new Subject(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getInt("required_hours")
        );
    }
}
