package ru.school.scheduler.dao;

import ru.school.scheduler.db.Database;
import ru.school.scheduler.model.HourStatus;
import ru.school.scheduler.model.ScheduleEntry;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDao {
    private static final String SELECT_WITH_NAMES = """
            SELECT se.id, se.class_id, sc.name AS class_name, se.lesson_date, se.lesson_number,
                   se.subject_id, s.name AS subject_name,
                   se.teacher_id, t.full_name AS teacher_name,
                   se.classroom_id, c.number AS classroom_number
            FROM schedule_entries se
            JOIN school_classes sc ON sc.id = se.class_id
            JOIN subjects s ON s.id = se.subject_id
            JOIN teachers t ON t.id = se.teacher_id
            JOIN classrooms c ON c.id = se.classroom_id
            """;

    public List<ScheduleEntry> findForDay(int classId, LocalDate date) throws SQLException {
        List<ScheduleEntry> entries = new ArrayList<>();
        String sql = SELECT_WITH_NAMES + """
                WHERE se.class_id = ? AND se.lesson_date = ?
                ORDER BY se.lesson_number
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, classId);
            statement.setDate(2, Date.valueOf(date));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    entries.add(map(resultSet));
                }
            }
        }
        return entries;
    }

    public void create(ScheduleEntry entry) throws SQLException {
        String sql = """
                INSERT INTO schedule_entries
                    (class_id, lesson_date, lesson_number, subject_id, teacher_id, classroom_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, entry);
            statement.executeUpdate();
        }
    }

    public void update(ScheduleEntry entry) throws SQLException {
        String sql = """
                UPDATE schedule_entries
                SET class_id = ?, lesson_date = ?, lesson_number = ?, subject_id = ?, teacher_id = ?, classroom_id = ?
                WHERE id = ?
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, entry);
            statement.setInt(7, entry.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM schedule_entries WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    public boolean isClassSlotBusy(int classId, LocalDate date, int lessonNumber, Integer excludeId) throws SQLException {
        return existsBusySlot("""
                SELECT COUNT(*) FROM schedule_entries
                WHERE class_id = ? AND lesson_date = ? AND lesson_number = ?
                """, classId, date, lessonNumber, excludeId);
    }

    public boolean isTeacherBusy(int teacherId, LocalDate date, int lessonNumber, Integer excludeId) throws SQLException {
        return existsBusySlot("""
                SELECT COUNT(*) FROM schedule_entries
                WHERE teacher_id = ? AND lesson_date = ? AND lesson_number = ?
                """, teacherId, date, lessonNumber, excludeId);
    }

    public boolean isClassroomBusy(int classroomId, LocalDate date, int lessonNumber, Integer excludeId) throws SQLException {
        return existsBusySlot("""
                SELECT COUNT(*) FROM schedule_entries
                WHERE classroom_id = ? AND lesson_date = ? AND lesson_number = ?
                """, classroomId, date, lessonNumber, excludeId);
    }

    public int countSubjectHours(int classId, int subjectId, Integer excludeId) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM schedule_entries
                WHERE class_id = ? AND subject_id = ?
                """;
        if (excludeId != null) {
            sql += " AND id <> ?";
        }
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, classId);
            statement.setInt(2, subjectId);
            if (excludeId != null) {
                statement.setInt(3, excludeId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    public List<HourStatus> findHourStatus(int classId) throws SQLException {
        List<HourStatus> statuses = new ArrayList<>();
        String sql = """
                SELECT s.id, s.name, s.required_hours, COUNT(se.id) AS planned_hours
                FROM subjects s
                LEFT JOIN schedule_entries se ON se.subject_id = s.id AND se.class_id = ?
                GROUP BY s.id, s.name, s.required_hours
                ORDER BY s.name
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, classId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    statuses.add(new HourStatus(
                            resultSet.getInt("id"),
                            resultSet.getString("name"),
                            resultSet.getInt("planned_hours"),
                            resultSet.getInt("required_hours")
                    ));
                }
            }
        }
        return statuses;
    }

    private boolean existsBusySlot(String baseSql, int ownerId, LocalDate date, int lessonNumber, Integer excludeId) throws SQLException {
        String sql = baseSql;
        if (excludeId != null) {
            sql += " AND id <> ?";
        }
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            statement.setDate(2, Date.valueOf(date));
            statement.setInt(3, lessonNumber);
            if (excludeId != null) {
                statement.setInt(4, excludeId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1) > 0;
            }
        }
    }

    private void fillStatement(PreparedStatement statement, ScheduleEntry entry) throws SQLException {
        statement.setInt(1, entry.getClassId());
        statement.setDate(2, Date.valueOf(entry.getLessonDate()));
        statement.setInt(3, entry.getLessonNumber());
        statement.setInt(4, entry.getSubjectId());
        statement.setInt(5, entry.getTeacherId());
        statement.setInt(6, entry.getClassroomId());
    }

    private ScheduleEntry map(ResultSet resultSet) throws SQLException {
        ScheduleEntry entry = new ScheduleEntry();
        entry.setId(resultSet.getInt("id"));
        entry.setClassId(resultSet.getInt("class_id"));
        entry.setClassName(resultSet.getString("class_name"));
        entry.setLessonDate(resultSet.getDate("lesson_date").toLocalDate());
        entry.setLessonNumber(resultSet.getInt("lesson_number"));
        entry.setSubjectId(resultSet.getInt("subject_id"));
        entry.setSubjectName(resultSet.getString("subject_name"));
        entry.setTeacherId(resultSet.getInt("teacher_id"));
        entry.setTeacherName(resultSet.getString("teacher_name"));
        entry.setClassroomId(resultSet.getInt("classroom_id"));
        entry.setClassroomNumber(resultSet.getString("classroom_number"));
        return entry;
    }
}
