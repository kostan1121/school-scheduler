package ru.school.scheduler.dao;

import ru.school.scheduler.db.Database;
import ru.school.scheduler.model.Classroom;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClassroomDao {
    public List<Classroom> findAll() throws SQLException {
        List<Classroom> classrooms = new ArrayList<>();
        String sql = "SELECT id, number, capacity, specification FROM classrooms ORDER BY number";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                classrooms.add(map(resultSet));
            }
        }
        return classrooms;
    }

    public Classroom findById(int id) throws SQLException {
        String sql = "SELECT id, number, capacity, specification FROM classrooms WHERE id = ?";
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

    public void create(Classroom classroom) throws SQLException {
        String sql = "INSERT INTO classrooms (number, capacity, specification) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classroom.getNumber());
            statement.setInt(2, classroom.getCapacity());
            statement.setString(3, classroom.getSpecification());
            statement.executeUpdate();
        }
    }

    public void update(Classroom classroom) throws SQLException {
        String sql = "UPDATE classrooms SET number = ?, capacity = ?, specification = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classroom.getNumber());
            statement.setInt(2, classroom.getCapacity());
            statement.setString(3, classroom.getSpecification());
            statement.setInt(4, classroom.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM classrooms WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Classroom map(ResultSet resultSet) throws SQLException {
        return new Classroom(
                resultSet.getInt("id"),
                resultSet.getString("number"),
                resultSet.getInt("capacity"),
                resultSet.getString("specification")
        );
    }
}
