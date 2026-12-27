package io.github.weihaoli2001.courseselection.repository.jdbc;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.TimeSlot;

class JdbcCourseRepositoryTest {
    private static final TimeSlot MON = slot(DayOfWeek.MONDAY, 9);
    private static final TimeSlot WED = slot(DayOfWeek.WEDNESDAY, 14);
    private static final TimeSlot TUE = slot(DayOfWeek.TUESDAY, 8);
    private static final TimeSlot FRI = slot(DayOfWeek.FRIDAY, 16);

    private final String id = newId();
    private Connection connection;
    private JdbcCourseRepository repo;

    private static String newId() {
        return "test-" + UUID.randomUUID().toString().substring(0, 15);
    }

    private static TimeSlot slot(DayOfWeek day, int hour) {
        return new TimeSlot(day, LocalTime.of(hour, 15), LocalTime.of(hour + 1, 45));
    }

    private Course course(TimeSlot... slots) {
        return new Course(id, "Java", 3, 40, "Alice", List.of(slots));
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
        repo = new JdbcCourseRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            try (Connection current = connection) {
                current.rollback();
            }
        }
    }

    // Course.equals compares only IDs. Check the mapped fields and unordered slots too.
    private void assertCourse(Course expected, Course actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getCredits(), actual.getCredits());
        assertEquals(expected.getCapacity(), actual.getCapacity());
        assertEquals(expected.getTeacherName(), actual.getTeacherName());
        assertEquals(expected.getTimeSlots().size(), actual.getTimeSlots().size());
        assertTrue(actual.getTimeSlots().containsAll(expected.getTimeSlots()));
    }

    private void assertListedOnce(List<Course> courses, Course expected) {
        int matches = 0;
        for (Course actual : courses) {
            if (expected.getId().equals(actual.getId())) {
                assertCourse(expected, actual);
                matches++;
            }
        }
        assertEquals(1, matches);
    }

    @Test
    void saveNewCourseMakesItVisibleInFindAll() {
        Course expected = course(MON);
        repo.save(expected);
        assertListedOnce(repo.findAll(), expected);
    }

    @Test
    void saveExistingIdUpdatesAllCourseFields() {
        repo.save(course(MON));
        Course updated = new Course(id, "SQL", 2, 25, "Bob", List.of(MON));
        repo.save(updated);
        assertListedOnce(repo.findAll(), updated);
    }

    @Test
    void findByIdReturnsExistingCourse() {
        Course expected = course(MON);
        repo.save(expected);
        assertCourse(expected, repo.findById(id).orElseThrow());
    }

    @Test
    void findByIdReturnsEmptyForMissingCourse() {
        assertTrue(repo.findById(id).isEmpty());
    }

    @Test
    void deleteMissingCourseReturnsFalse() {
        assertFalse(repo.deleteById(id));
    }

    @Test
    void deleteRemovesCourseAndTimeSlots() throws SQLException {
        repo.save(course(MON, WED));
        assertTrue(repo.deleteById(id));
        assertTrue(repo.findById(id).isEmpty());
        // An inner join alone cannot distinguish a deleted course from one with no slots.
        assertEquals(0, countRows("SELECT COUNT(*) FROM course WHERE id = ?"));
        assertEquals(0, countRows("SELECT COUNT(*) FROM course_timeslot WHERE course_id = ?"));
    }

    @Test
    void savePreservesMultipleTimeSlots() {
        Course expected = course(FRI, MON, WED);
        repo.save(expected);
        assertCourse(expected, repo.findById(id).orElseThrow());
    }

    @Test
    void saveReplacesAllOldTimeSlots() {
        repo.save(course(MON, WED, FRI));
        Course updated = course(TUE);
        repo.save(updated);
        assertCourse(updated, repo.findById(id).orElseThrow());
    }

    @Test
    void findAllGroupsTimeSlotsByCourse() {
        int initialSize = repo.findAll().size();
        Course java = course(MON, WED);
        Course python = new Course(newId(), "Python", 2, 25, "Bob", List.of(TUE, FRI));
        repo.save(java);
        repo.save(python);
        List<Course> courses = repo.findAll();
        assertEquals(initialSize + 2, courses.size());
        assertListedOnce(courses, java);
        assertListedOnce(courses, python);
    }

    @Test
    void findAllReturnsEmptyListWhenNoCoursesExist() throws SQLException {
        // Never clear existing development data to force this precondition.
        try (PreparedStatement stmt = connection.prepareStatement("SELECT id FROM course LIMIT 1");
                ResultSet rs = stmt.executeQuery()) {
            assumeTrue(!rs.next(), "Requires an empty course table");
        }
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        repo.save(course(MON));
        List<Course> courses = repo.findAll();
        assertThrows(UnsupportedOperationException.class, () -> courses.clear());
    }

    @Test
    void foreignKeyRejectsDeletionOfEnrolledCourse() throws SQLException {
        saveEnrolledCourse();
        assertDeletionRejected();
        assertEquals(1, countRows("SELECT COUNT(*) FROM course WHERE id = ?"));
        assertEquals(1, countRows("SELECT COUNT(*) FROM enrollment WHERE course_id = ?"));
    }

    @Test
    void rollbackAfterRejectedDeletionRestoresAllTimeSlots() throws SQLException {
        Course expected = saveEnrolledCourse();
        Savepoint beforeDelete = connection.setSavepoint();
        assertDeletionRejected();
        assertEquals(0, countRows("SELECT COUNT(*) FROM course_timeslot WHERE course_id = ?"));
        connection.rollback(beforeDelete);
        assertCourse(expected, repo.findById(id).orElseThrow());
        assertEquals(1, countRows("SELECT COUNT(*) FROM enrollment WHERE course_id = ?"));
    }

    private Course saveEnrolledCourse() throws SQLException {
        Course course = course(MON, WED);
        repo.save(course);
        String studentId = newId();
        try (PreparedStatement student = connection.prepareStatement(
                "INSERT INTO student (id, name) VALUES (?, 'Sam')");
                PreparedStatement enrollment = connection.prepareStatement(
                        "INSERT INTO enrollment (student_id, course_id, enrolled_at) VALUES (?, ?, NOW())")) {
            student.setString(1, studentId);
            student.executeUpdate();
            enrollment.setString(1, studentId);
            enrollment.setString(2, id);
            enrollment.executeUpdate();
        }
        return course;
    }

    private void assertDeletionRejected() {
        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> repo.deleteById(id));
        SQLException cause = assertInstanceOf(SQLException.class, failure.getCause());
        assertEquals("23000", cause.getSQLState());
        // MySQL reports a referenced parent row with or without constraint details.
        int code = cause.getErrorCode();
        assertTrue(code == 1217 || code == 1451, "Unexpected MySQL error: " + code);
    }

    private int countRows(String sql) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                assertTrue(rs.next());
                return rs.getInt(1);
            }
        }
    }
}
