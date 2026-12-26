package io.github.weihaoli2001.courseselection.repository.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryEnrollmentRepository;

public class InMemoryEnrollmentRepositoryTest {
    private static final LocalDateTime DEFAULT_ENROLLED_AT = LocalDateTime.of(2026, 12, 4, 8, 30);

    private InMemoryEnrollmentRepository repo;

    private static Enrollment enrollment(String studentId, String courseId) {
        return new Enrollment(studentId, courseId, DEFAULT_ENROLLED_AT);
    }

    @BeforeEach
    void setUp() {
        repo = new InMemoryEnrollmentRepository();
    }

    @Test
    void saveWithExistingKeyOverwritesEnrollment() {
        LocalDateTime later = DEFAULT_ENROLLED_AT.plusDays(1);
        repo.save(enrollment("S1", "CS101"));
        repo.save(new Enrollment("S1", "CS101", later));

        List<Enrollment> result = repo.findByStudentId("S1");
        assertEquals(1, result.size());
        // equals ignores enrolledAt, so check it explicitly
        assertEquals(later, result.get(0).getEnrolledAt());
    }

    @Test
    void existsReturnsTrueForSavedEnrollment() {
        repo.save(enrollment("S1", "CS101"));

        assertTrue(repo.existsByStudentIdAndCourseId("S1", "CS101"));
    }

    @Test
    void existsReturnsFalseWhenOnlyOneIdMatches() {
        repo.save(enrollment("S1", "CS101"));

        assertFalse(repo.existsByStudentIdAndCourseId("S1", "MA201"));
        assertFalse(repo.existsByStudentIdAndCourseId("S2", "CS101"));
    }

    @Test
    void deleteReturnsTrueAndOnlyRemovesTargetEnrollment() {
        repo.save(enrollment("S1", "CS101"));
        repo.save(enrollment("S1", "MA201"));
        repo.save(enrollment("S2", "CS101"));

        assertTrue(repo.deleteByStudentIdAndCourseId("S1", "CS101"));

        assertEquals(List.of(enrollment("S1", "MA201")), repo.findByStudentId("S1"));
        assertEquals(List.of(enrollment("S2", "CS101")), repo.findByStudentId("S2"));
    }

    @Test
    void deleteReturnsFalseWhenNotExists() {
        repo.save(enrollment("S1", "CS101"));

        assertFalse(repo.deleteByStudentIdAndCourseId("S1", "MA201"));
        assertEquals(1, repo.findByStudentId("S1").size());
    }

    @Test
    void countByCourseIdCountsOnlyTargetCourse() {
        repo.save(enrollment("S1", "CS101"));
        repo.save(enrollment("S2", "CS101"));
        repo.save(enrollment("S1", "MA201"));

        // new String creates a distinct object, so comparing ids with == fails
        assertEquals(2, repo.countByCourseId(new String("CS101")));
    }

    @Test
    void countByCourseIdReturnsZeroWhenNoEnrollment() {
        repo.save(enrollment("S1", "CS101"));

        assertEquals(0, repo.countByCourseId("MA201"));
    }

    @Test
    void findByStudentIdReturnsOnlyTargetStudentInInsertionOrder() {
        repo.save(enrollment("S1", "MA201"));
        repo.save(enrollment("S2", "CS101"));
        repo.save(enrollment("S1", "CS101"));

        // new String creates a distinct object, so comparing ids with == fails
        assertEquals(List.of(enrollment("S1", "MA201"), enrollment("S1", "CS101")),
                repo.findByStudentId(new String("S1")));
    }

    @Test
    void findByStudentIdReturnsEmptyListWhenNoEnrollment() {
        repo.save(enrollment("S1", "CS101"));

        assertTrue(repo.findByStudentId("S2").isEmpty());
    }

    @Test
    void findByStudentIdReturnsUnmodifiableList() {
        repo.save(enrollment("S1", "CS101"));
        List<Enrollment> enrollments = repo.findByStudentId("S1");

        assertThrows(UnsupportedOperationException.class,
                () -> enrollments.add(enrollment("S1", "MA201")));
    }
}
