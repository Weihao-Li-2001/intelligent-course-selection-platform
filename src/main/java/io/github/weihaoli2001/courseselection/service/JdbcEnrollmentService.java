package io.github.weihaoli2001.courseselection.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.util.function.Consumer;

import io.github.weihaoli2001.courseselection.repository.CourseRepository;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.StudentRepository;
import io.github.weihaoli2001.courseselection.repository.jdbc.ConnectionFactory;
import io.github.weihaoli2001.courseselection.repository.jdbc.JdbcCourseRepository;
import io.github.weihaoli2001.courseselection.repository.jdbc.JdbcEnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.jdbc.JdbcStudentRepository;

public class JdbcEnrollmentService {
    private final ConnectionFactory connectionFactory;
    private final Clock clock;

    public JdbcEnrollmentService(ConnectionFactory connectionFactory, Clock clock) {
        this.connectionFactory = connectionFactory;
        this.clock = clock;
    }

    public void enroll(String studentId, String courseId) {
        executeInTransaction(service -> service.enroll(studentId, courseId));
    }

    public void drop(String studentId, String courseId) {
        executeInTransaction(service -> service.drop(studentId, courseId));
    }

    private void executeInTransaction(Consumer<EnrollmentService> action) {
        try (Connection connection = connectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                CourseRepository courseRepository = new JdbcCourseRepository(connection);
                StudentRepository studentRepository = new JdbcStudentRepository(connection);
                EnrollmentRepository enrollmentRepository = new JdbcEnrollmentRepository(connection);
                EnrollmentService enrollmentService = new EnrollmentService(studentRepository, courseRepository,
                        enrollmentRepository, clock);
                action.accept(enrollmentService);
                connection.commit();

            } catch (RuntimeException | SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Transaction failed", e);
        }
    }
}
