package io.github.weihaoli2001.courseselection.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.delegatesTo;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import io.github.weihaoli2001.courseselection.exception.CourseFullException;
import io.github.weihaoli2001.courseselection.exception.DuplicateEnrollmentException;
import io.github.weihaoli2001.courseselection.exception.EnrollmentNotFoundException;
import io.github.weihaoli2001.courseselection.exception.TimeConflictException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.repository.jdbc.ConnectionFactory;
import io.github.weihaoli2001.courseselection.repository.jdbc.JdbcCourseRepository;
import io.github.weihaoli2001.courseselection.repository.jdbc.JdbcEnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.jdbc.JdbcStudentRepository;
import io.github.weihaoli2001.courseselection.support.TestDatabase;

class JdbcEnrollmentServiceTest {
    private static final LocalDateTime ORIGINAL_TIME = LocalDateTime.of(2026, 12, 28, 9, 0);
    private final String studentId = newId();
    private final String courseId = newId();
    private final String otherStudentId = newId();
    private final String otherCourseId = newId();
    private ConnectionFactory factory;
    private JdbcEnrollmentService service;

    private static String newId() {
        return "test-" + UUID.randomUUID().toString().substring(0, 15);
    }

    @BeforeEach
    void setUp() throws SQLException {
        factory = TestDatabase.createConnectionFactory();
        service = new JdbcEnrollmentService(factory, Clock.systemUTC());
        TimeSlot slot = new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0));
        try (Connection connection = factory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                JdbcStudentRepository students = new JdbcStudentRepository(connection);
                students.save(new Student(studentId, "Alice"));
                students.save(new Student(otherStudentId, "Bob"));
                JdbcCourseRepository courses = new JdbcCourseRepository(connection);
                courses.save(new Course(courseId, "Java", 3, 40, "Sam", List.of(slot)));
                TimeSlot overlapping = new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.NOON);
                courses.save(new Course(otherCourseId, "SQL", 3, 1, "Kim", List.of(overlapping)));
                connection.commit();
            } catch (RuntimeException | SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    @Test
    void enrollCommitsNewEnrollment() throws SQLException {
        service.enroll(studentId, courseId);

        assertTrue(enrollmentExistsOnNewConnection());
    }

    @Test
    void dropCommitsRemovalOfExistingEnrollment() throws SQLException {
        saveEnrollment(studentId, courseId);
        assertTrue(enrollmentExistsOnNewConnection());

        service.drop(studentId, courseId);

        assertFalse(enrollmentExistsOnNewConnection());
    }

    @Test
    void enrollThenDropCommitsEachChangeIndependently() throws SQLException {
        service.enroll(studentId, courseId);
        assertTrue(enrollmentExistsOnNewConnection());

        service.drop(studentId, courseId);
        assertFalse(enrollmentExistsOnNewConnection());
    }

    @Test
    void commitFailureRollsBackInsertedEnrollmentBeforeClosingConnection() throws SQLException {
        SQLException failure = new SQLException("Simulated failure before commit");
        try (Connection real = factory.getConnection()) {
            Connection controlled = mock(Connection.class, delegatesTo(real));
            ConnectionFactory controlledFactory = mock(ConnectionFactory.class);
            when(controlledFactory.getConnection()).thenReturn(controlled);
            JdbcEnrollmentService target = new JdbcEnrollmentService(controlledFactory, Clock.systemUTC());

            // Check the uncommitted row on the writing connection before simulating failure.
            doAnswer(invocation -> {
                assertTrue(new JdbcEnrollmentRepository(real).existsByStudentIdAndCourseId(studentId, courseId));
                throw failure;
            }).when(controlled).commit();

            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> target.enroll(studentId, courseId));

            assertSame(failure, error.getCause());
            assertEquals(0, failure.getSuppressed().length);
            InOrder calls = inOrder(controlled);
            calls.verify(controlled).commit();
            calls.verify(controlled).rollback();
            calls.verify(controlled).close();
            assertTrue(real.isClosed());
        }
        assertFalse(enrollmentExistsOnNewConnection());
    }

    @Test
    void duplicateEnrollmentPreservesOriginalTimestamp() throws SQLException {
        saveEnrollment(studentId, courseId);

        assertThrows(DuplicateEnrollmentException.class, () -> service.enroll(studentId, courseId));

        assertOnlyOriginalEnrollment(studentId, courseId);
    }

    @Test
    void fullCourseKeepsItsOnlySeatForOriginalStudent() throws SQLException {
        saveEnrollment(otherStudentId, otherCourseId);

        assertThrows(CourseFullException.class, () -> service.enroll(studentId, otherCourseId));

        assertOnlyOriginalEnrollment(otherStudentId, otherCourseId);
        try (Connection connection = factory.getConnection()) {
            JdbcEnrollmentRepository repo = new JdbcEnrollmentRepository(connection);
            assertEquals(1, repo.countByCourseId(otherCourseId));
            assertTrue(repo.findByStudentId(studentId).isEmpty());
        }
    }

    @Test
    void timeConflictPreservesOriginalSchedule() throws SQLException {
        saveEnrollment(studentId, courseId);

        assertThrows(TimeConflictException.class, () -> service.enroll(studentId, otherCourseId));

        assertOnlyOriginalEnrollment(studentId, courseId);
    }

    @Test
    void droppingMissingEnrollmentPreservesOtherPairs() throws SQLException {
        saveEnrollment(studentId, otherCourseId);
        saveEnrollment(otherStudentId, courseId);

        assertThrows(EnrollmentNotFoundException.class, () -> service.drop(studentId, courseId));

        assertOnlyOriginalEnrollment(studentId, otherCourseId);
        assertOnlyOriginalEnrollment(otherStudentId, courseId);
    }

    private void saveEnrollment(String student, String course) throws SQLException {
        try (Connection connection = factory.getConnection()) {
            connection.setAutoCommit(true);
            new JdbcEnrollmentRepository(connection).save(new Enrollment(student, course, ORIGINAL_TIME));
        }
    }

    private void assertOnlyOriginalEnrollment(String student, String course) throws SQLException {
        try (Connection connection = factory.getConnection()) {
            List<Enrollment> rows = new JdbcEnrollmentRepository(connection).findByStudentId(student);
            assertEquals(1, rows.size());
            assertEquals(student, rows.get(0).getStudentId());
            assertEquals(course, rows.get(0).getCourseId());
            assertEquals(ORIGINAL_TIME, rows.get(0).getEnrolledAt());
        }
    }

    private boolean enrollmentExistsOnNewConnection() throws SQLException {
        try (Connection connection = factory.getConnection()) {
            return new JdbcEnrollmentRepository(connection).existsByStudentIdAndCourseId(studentId, courseId);
        }
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (factory == null) {
            return;
        }
        try (Connection connection = factory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                deleteById(connection, "DELETE FROM enrollment WHERE student_id = ?", studentId);
                deleteById(connection, "DELETE FROM enrollment WHERE student_id = ?", otherStudentId);
                deleteById(connection, "DELETE FROM course_timeslot WHERE course_id = ?", otherCourseId);
                deleteById(connection, "DELETE FROM course WHERE id = ?", otherCourseId);
                deleteById(connection, "DELETE FROM student WHERE id = ?", otherStudentId);
                deleteById(connection, "DELETE FROM course_timeslot WHERE course_id = ?", courseId);
                deleteById(connection, "DELETE FROM course WHERE id = ?", courseId);
                deleteById(connection, "DELETE FROM student WHERE id = ?", studentId);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void deleteById(Connection connection, String sql, String id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.executeUpdate();
        }
    }
}
