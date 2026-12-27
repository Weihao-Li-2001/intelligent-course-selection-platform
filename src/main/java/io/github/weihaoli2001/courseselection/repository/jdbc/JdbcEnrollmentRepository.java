package io.github.weihaoli2001.courseselection.repository.jdbc;

import java.sql.Timestamp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;

public class JdbcEnrollmentRepository implements EnrollmentRepository {
    private final Connection connection;

    public JdbcEnrollmentRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Enrollment enrollment) {
        String insertEnrollmentSql = """
                INSERT INTO enrollment(student_id, course_id, enrolled_at)
                VALUES(?, ?, ?)
                ON DUPLICATE KEY
                UPDATE enrolled_at = ?;
                """;
        try (PreparedStatement stmt = connection.prepareStatement(insertEnrollmentSql)) {
            stmt.setString(1, enrollment.getStudentId());
            stmt.setString(2, enrollment.getCourseId());
            stmt.setTimestamp(3, Timestamp.valueOf(enrollment.getEnrolledAt()));
            stmt.setTimestamp(4, Timestamp.valueOf(enrollment.getEnrolledAt()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save enrollment", e);
        }
    }

    @Override
    public boolean deleteByStudentIdAndCourseId(String studentId, String courseId) {
        String deleteEnrollmentSql = """
                DELETE FROM enrollment
                WHERE student_id = ? AND course_id = ?;
                """;
        try (PreparedStatement stmt = connection.prepareStatement(deleteEnrollmentSql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, courseId);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete enrollment by student id and course id", e);
        }
    }

    @Override
    public int countByCourseId(String courseId) {
        String countByCourseIdSql = """
                SELECT COUNT(*) AS num_of_enrolled
                FROM enrollment
                WHERE course_id = ?;
                """;
        try (PreparedStatement stmt = connection.prepareStatement(countByCourseIdSql)) {
            stmt.setString(1, courseId);
            try (
                    ResultSet rs = stmt.executeQuery();) {
                rs.next();
                return rs.getInt("num_of_enrolled");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to count enrollments by course id", e);
        }
    }

    @Override
    public List<Enrollment> findByStudentId(String studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String findByStudentIdSql = """
                SELECT student_id, course_id, enrolled_at
                FROM enrollment
                WHERE student_id = ?;
                """;
        try (PreparedStatement stmt = connection.prepareStatement(findByStudentIdSql)) {
            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(new Enrollment(studentId, rs.getString("course_id"),
                            rs.getTimestamp("enrolled_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find enrollments by student id", e);
        }
        return List.copyOf(enrollments);
    }

    @Override
    public boolean existsByStudentIdAndCourseId(String studentId, String courseId) {
        String existsByStudentIdAndCourseIdSql = """
                SELECT 1
                FROM enrollment
                WHERE student_id = ? AND course_id = ?;
                """;
        try (PreparedStatement stmt = connection.prepareStatement(existsByStudentIdAndCourseIdSql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, courseId);
            try (
                    ResultSet rs = stmt.executeQuery();) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find enrollment by student id and course id", e);
        }
    }
}
