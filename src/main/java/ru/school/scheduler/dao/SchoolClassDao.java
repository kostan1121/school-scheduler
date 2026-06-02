package ru.school.scheduler.dao;

import ru.school.scheduler.db.Database;
import ru.school.scheduler.model.SchoolClass;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SchoolClassDao {
    public List<SchoolClass> findAll() throws SQLException {
        List<SchoolClass> classes = new ArrayList<>();
        String sql = "SELECT id, name, student_count FROM school_classes ORDER BY name";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                classes.add(map(resultSet));
            }
        }
        return classes;
    }

    public SchoolClass findById(int id) throws SQLException {
        String sql = "SELECT id, name, student_count FROM school_classes WHERE id = ?";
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

    public void create(SchoolClass schoolClass) throws SQLException {
        String sql = "INSERT INTO school_classes (name, student_count) VALUES (?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, schoolClass.getName());
            statement.setInt(2, schoolClass.getStudentCount());
            statement.executeUpdate();
        }
    }

    public void update(SchoolClass schoolClass) throws SQLException {
        String sql = "UPDATE school_classes SET name = ?, student_count = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, schoolClass.getName());
            statement.setInt(2, schoolClass.getStudentCount());
            statement.setInt(3, schoolClass.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM school_classes WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private SchoolClass map(ResultSet resultSet) throws SQLException {
        return new SchoolClass(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getInt("student_count")
        );
    }
}
