package ru.school.scheduler.dao;

import ru.school.scheduler.db.Database;
import ru.school.scheduler.model.Subject;
import ru.school.scheduler.model.Teacher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TeacherDao {
    public List<Teacher> findAll() throws SQLException {
        String sql = """
                SELECT t.id, t.full_name, t.phone, t.email,
                       s.id AS subject_id, s.name AS subject_name, s.required_hours
                FROM teachers t
                LEFT JOIN teacher_subjects ts ON ts.teacher_id = t.id
                LEFT JOIN subjects s ON s.id = ts.subject_id
                ORDER BY t.full_name, s.name
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapTeachers(resultSet);
        }
    }

    public List<Teacher> findBySubject(int subjectId) throws SQLException {
        String sql = """
                SELECT t.id, t.full_name, t.phone, t.email,
                       s.id AS subject_id, s.name AS subject_name, s.required_hours
                FROM teachers t
                JOIN teacher_subjects requested ON requested.teacher_id = t.id AND requested.subject_id = ?
                LEFT JOIN teacher_subjects ts ON ts.teacher_id = t.id
                LEFT JOIN subjects s ON s.id = ts.subject_id
                ORDER BY t.full_name, s.name
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapTeachers(resultSet);
            }
        }
    }

    public boolean teacherCanTeach(int teacherId, int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM teacher_subjects WHERE teacher_id = ? AND subject_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, teacherId);
            statement.setInt(2, subjectId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1) > 0;
            }
        }
    }

    public void create(Teacher teacher) throws SQLException {
        String sql = "INSERT INTO teachers (full_name, phone, email) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, teacher.getFullName());
                statement.setString(2, teacher.getPhone());
                statement.setString(3, teacher.getEmail());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        teacher.setId(keys.getInt(1));
                    }
                }
                saveTeacherSubjects(connection, teacher);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void update(Teacher teacher) throws SQLException {
        String sql = "UPDATE teachers SET full_name = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, teacher.getFullName());
                statement.setString(2, teacher.getPhone());
                statement.setString(3, teacher.getEmail());
                statement.setInt(4, teacher.getId());
                statement.executeUpdate();

                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM teacher_subjects WHERE teacher_id = ?")) {
                    delete.setInt(1, teacher.getId());
                    delete.executeUpdate();
                }
                saveTeacherSubjects(connection, teacher);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM teachers WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private void saveTeacherSubjects(Connection connection, Teacher teacher) throws SQLException {
        String sql = "INSERT INTO teacher_subjects (teacher_id, subject_id) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Subject subject : teacher.getSubjects()) {
                statement.setInt(1, teacher.getId());
                statement.setInt(2, subject.getId());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private List<Teacher> mapTeachers(ResultSet resultSet) throws SQLException {
        Map<Integer, Teacher> teachers = new LinkedHashMap<>();
        while (resultSet.next()) {
            int teacherId = resultSet.getInt("id");
            Teacher teacher = teachers.computeIfAbsent(teacherId, id -> {
                Teacher created = new Teacher();
                created.setId(id);
                try {
                    created.setFullName(resultSet.getString("full_name"));
                    created.setPhone(resultSet.getString("phone"));
                    created.setEmail(resultSet.getString("email"));
                } catch (SQLException exception) {
                    throw new IllegalStateException(exception);
                }
                return created;
            });

            int subjectId = resultSet.getInt("subject_id");
            if (!resultSet.wasNull()) {
                teacher.getSubjects().add(new Subject(
                        subjectId,
                        resultSet.getString("subject_name"),
                        resultSet.getInt("required_hours")
                ));
            }
        }
        return new ArrayList<>(teachers.values());
    }
}
