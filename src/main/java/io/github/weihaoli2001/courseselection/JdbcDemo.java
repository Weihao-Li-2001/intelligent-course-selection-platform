package io.github.weihaoli2001.courseselection;

import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.repository.jdbc.ConnectionFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcDemo {
    public static void main(String[] args) {
        String url = System.getenv("DB_URL");
        String username = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");

        ConnectionFactory factory = new ConnectionFactory(url, username, password);

        // String sql = "INSERT INTO student(id, name) VALUES(?, ?)";
        String sql = "SELECT id, name FROM student";

        List<Student> students = new ArrayList<>();

        try (
                Connection connection = factory.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();) {
            System.out.println("Connected to MySQL!");
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                students.add(new Student(id, name));
                // stmt.setString(1, name);
                // stmt.executeUpdate
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        for (Student student : students) {
            System.out.println(student.getId());
            System.out.println(student.getName());
        }
    }
}
