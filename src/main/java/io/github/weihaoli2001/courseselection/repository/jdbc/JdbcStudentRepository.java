package io.github.weihaoli2001.courseselection.repository.jdbc;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.weihaoli2001.courseselection.repository.StudentRepository;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.cdimascio.dotenv.Dotenv;

public class JdbcStudentRepository implements StudentRepository {
    /*
     * Dotenv dotenv = Dotenv.load();
     * 
     * String url = dotenv.get("DB_URL");
     * String username = dotenv.get("DB_USERNAME");
     * String password = dotenv.get("DB_PASSWORD");
     * 
     * ConnectionFactory factory = new ConnectionFactory(null, null, null);
     */

    private final Connection connection;

    public JdbcStudentRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Student student) {
        String sql = """
                INSERT INTO student(id, name)
                VALUES(?, ?)
                ON DUPLICATE KEY
                UPDATE name = ?;
                """;
        try (
                PreparedStatement stmt = connection.prepareStatement(sql);
        // ResultSet rs = stmt.executeQuery();
        ) {
            stmt.setString(1, student.getId());
            stmt.setString(2, student.getName());
            stmt.setString(3, student.getName());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save student", e);
        }
    }

    @Override
    public Optional<Student> findById(String studentId) {
        String sql = """
                SELECT id, name
                FROM student
                WHERE id = ?;
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Student(rs.getString("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find student by id", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = """
                SELECT id, name
                FROM student;
                """;
        List<Student> students = new ArrayList<>();
        try (
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();) {
            while (rs.next()) {
                Student student = new Student(rs.getString("id"), rs.getString("name"));
                students.add(student);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find all students", e);
        }
        return List.copyOf(students);
    }
}
