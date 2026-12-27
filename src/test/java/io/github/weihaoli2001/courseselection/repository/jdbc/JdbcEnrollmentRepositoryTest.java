package io.github.weihaoli2001.courseselection.repository.jdbc;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.model.TimeSlot;

class JdbcEnrollmentRepositoryTest {
    private static final LocalDateTime FIRST = LocalDateTime.of(2026, 12, 27, 9, 15, 30);
    private static final LocalDateTime LATER = FIRST.plusDays(1).plusHours(2);

    private final String alice = newId();
    private final String bob = newId();
    private final String javaId = newId();
    private final String sqlId = newId();
    private Connection connection;
    private JdbcEnrollmentRepository repo;

    private static String newId() {
        return "test-" + UUID.randomUUID().toString().substring(0, 15);
    }

    @BeforeEach
    void setUp() throws SQLException {
        Dotenv config = Dotenv.configure().ignoreIfMissing().load();
        String url = config.get("DB_URL");
        assumeTrue("jdbc:mysql://localhost:3306/course_selection".equals(url),
                "These tests require the local course_selection database");
        ConnectionFactory factory = new ConnectionFactory(
                url, config.get("DB_USERNAME"), config.get("DB_PASSWORD"));
        connection = factory.getConnection();
        connection.setAutoCommit(false);
        repo = new JdbcEnrollmentRepository(connection);

        JdbcStudentRepository students = new JdbcStudentRepository(connection);
        students.save(new Student(alice, "Alice"));
        students.save(new Student(bob, "Bob"));
        JdbcCourseRepository courses = new JdbcCourseRepository(connection);
        courses.save(course(javaId, "Java", DayOfWeek.MONDAY));
        courses.save(course(sqlId, "SQL", DayOfWeek.TUESDAY));
    }

    private Course course(String id, String name, DayOfWeek day) {
        TimeSlot slot = new TimeSlot(day, LocalTime.of(9, 0), LocalTime.of(11, 0));
        return new Course(id, name, 3, 40, "Sam", List.of(slot));
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            try (Connection current = connection) {
                current.rollback();
            }
        }
    }

    @Test
    void savePreservesBothIdsAndEnrollmentTime() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        List<Enrollment> rows = repo.findByStudentId(alice);
        assertEquals(1, rows.size());
        Enrollment saved = rows.get(0);
        assertEquals(alice, saved.getStudentId());
        assertEquals(javaId, saved.getCourseId());
        assertEquals(FIRST, saved.getEnrolledAt());
    }

    @Test
    void saveExistingPairUpdatesTimeWithoutAddingAnotherRow() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        repo.save(new Enrollment(alice, javaId, LATER));
        List<Enrollment> rows = repo.findByStudentId(alice);
        assertEquals(1, rows.size());
        assertEquals(javaId, rows.get(0).getCourseId());
        // Enrollment.equals ignores the timestamp.
        assertEquals(LATER, rows.get(0).getEnrolledAt());
    }

    @Test
    void saveRejectsMissingStudent() {
        assertForeignKeyViolation(new Enrollment(newId(), javaId, FIRST));
    }

    @Test
    void saveRejectsMissingCourse() {
        assertForeignKeyViolation(new Enrollment(alice, newId(), FIRST));
    }

    private void assertForeignKeyViolation(Enrollment enrollment) {
        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> repo.save(enrollment));
        SQLException cause = assertInstanceOf(SQLException.class, failure.getCause());
        assertEquals("23000", cause.getSQLState());
        // MySQL can report a missing parent row with or without constraint details.
        int code = cause.getErrorCode();
        assertTrue(code == 1216 || code == 1452, "Unexpected MySQL error: " + code);
    }

    @Test
    void deleteExistingPairReturnsTrueAndRemovesEnrollment() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        assertTrue(repo.deleteByStudentIdAndCourseId(alice, javaId));
        assertTrue(repo.findByStudentId(alice).isEmpty());
    }

    @Test
    void deleteMissingPairReturnsFalse() {
        assertFalse(repo.deleteByStudentIdAndCourseId(alice, javaId));
    }

    @Test
    void deletePreservesOtherPairsSharingEitherId() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        repo.save(new Enrollment(alice, sqlId, LATER));
        repo.save(new Enrollment(bob, javaId, LATER));
        assertTrue(repo.deleteByStudentIdAndCourseId(alice, javaId));
        assertEquals(List.of(new Enrollment(alice, sqlId, LATER)), repo.findByStudentId(alice));
        assertEquals(List.of(new Enrollment(bob, javaId, LATER)), repo.findByStudentId(bob));
    }

    @Test
    void countReturnsZeroForEmptyCourse() {
        assertEquals(0, repo.countByCourseId(javaId));
    }

    @Test
    void countIncludesAllStudentsInOneCourse() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        repo.save(new Enrollment(bob, javaId, LATER));
        assertEquals(2, repo.countByCourseId(javaId));
    }

    @Test
    void countExcludesEnrollmentsInOtherCourses() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        repo.save(new Enrollment(bob, javaId, FIRST));
        repo.save(new Enrollment(alice, sqlId, LATER));
        assertEquals(2, repo.countByCourseId(javaId));
        assertEquals(1, repo.countByCourseId(sqlId));
    }

    @Test
    void findReturnsEmptyListForStudentWithoutEnrollments() {
        repo.save(new Enrollment(bob, sqlId, FIRST));
        assertTrue(repo.findByStudentId(alice).isEmpty());
    }

    @Test
    void findReturnsOnlyTheRequestedStudentsEnrollmentsInAnyOrder() {
        Enrollment javaEnrollment = new Enrollment(alice, javaId, FIRST);
        Enrollment sqlEnrollment = new Enrollment(alice, sqlId, LATER);
        repo.save(javaEnrollment);
        repo.save(sqlEnrollment);
        repo.save(new Enrollment(bob, javaId, LATER));
        repo.save(new Enrollment(bob, sqlId, FIRST));

        List<Enrollment> rows = repo.findByStudentId(alice);
        assertEquals(2, rows.size());
        assertTrue(rows.contains(javaEnrollment));
        assertTrue(rows.contains(sqlEnrollment));
        for (Enrollment row : rows) {
            LocalDateTime expected = javaId.equals(row.getCourseId()) ? FIRST : LATER;
            assertEquals(expected, row.getEnrolledAt());
        }
    }

    @Test
    void findReturnsUnmodifiableList() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        List<Enrollment> rows = repo.findByStudentId(alice);
        assertThrows(UnsupportedOperationException.class, () -> rows.clear());
    }

    @Test
    void existsReturnsTrueForSavedPair() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        assertTrue(repo.existsByStudentIdAndCourseId(alice, javaId));
    }

    @Test
    void existsReturnsFalseForStudentWithoutEnrollments() {
        assertFalse(repo.existsByStudentIdAndCourseId(alice, javaId));
    }

    @Test
    void existsReturnsFalseWhenIdsOnlyOccurInSeparatePairs() {
        repo.save(new Enrollment(alice, javaId, FIRST));
        repo.save(new Enrollment(bob, sqlId, LATER));
        assertFalse(repo.existsByStudentIdAndCourseId(alice, sqlId));
    }
}
