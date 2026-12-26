package io.github.weihaoli2001.courseselection.repository.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryCourseRepository;

public class InMemoryCourseRepositoryTest {
    private static final List<TimeSlot> DEFAULT_TIME_SLOTS = List
            .of(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 30)));

    private InMemoryCourseRepository repo;

    // Only id and name matter to the repository; the other fields use fixed defaults.
    private static Course course(String id, String name) {
        return new Course(id, name, 4, 30, "Lily", DEFAULT_TIME_SLOTS);
    }

    @BeforeEach
    void setUp() {
        repo = new InMemoryCourseRepository();
    }

    @Test
    void saveWithExistingIdOverwritesCourse() {
        repo.save(course("CS101", "Data Structure"));
        repo.save(course("CS101", "Algorithms"));

        assertEquals(1, repo.findAll().size());
        Optional<Course> result = repo.findById("CS101");
        assertTrue(result.isPresent());
        assertEquals("Algorithms", result.get().getName());
    }

    @Test
    void findAllReturnsAllSavedCoursesInInsertionOrder() {
        repo.save(course("CS101", "Data Structure"));
        repo.save(course("MA201", "Linear Algebra"));

        assertEquals(List.of(course("CS101", "Data Structure"), course("MA201", "Linear Algebra")),
                repo.findAll());
    }

    @Test
    void findAllReturnsEmptyListWhenRepoIsEmpty() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        repo.save(course("CS101", "Data Structure"));
        List<Course> courses = repo.findAll();

        assertThrows(UnsupportedOperationException.class,
                () -> courses.add(course("MA201", "Linear Algebra")));
    }

    @Test
    void findByIdReturnsSavedCourse() {
        repo.save(course("CS101", "Data Structure"));
        repo.save(course("MA201", "Linear Algebra"));

        // look up the second course, so an implementation that always returns the first one fails
        Optional<Course> result = repo.findById("MA201");
        assertTrue(result.isPresent());
        assertEquals("Linear Algebra", result.get().getName());
    }

    @Test
    void findByIdReturnsEmptyWhenNotExists() {
        repo.save(course("CS101", "Data Structure"));

        assertTrue(repo.findById("MA201").isEmpty());
    }

    @Test
    void deleteByIdRemovesExistingCourseAndReturnsTrue() {
        repo.save(course("CS101", "Data Structure"));

        assertTrue(repo.deleteById("CS101"));
        assertTrue(repo.findById("CS101").isEmpty());
    }

    @Test
    void deleteByIdReturnsFalseWhenNotExists() {
        repo.save(course("CS101", "Data Structure"));

        assertFalse(repo.deleteById("MA201"));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void deleteByIdOnlyRemovesTargetCourse() {
        repo.save(course("CS101", "Data Structure"));
        repo.save(course("MA201", "Linear Algebra"));

        repo.deleteById("CS101");

        assertEquals(List.of(course("MA201", "Linear Algebra")), repo.findAll());
    }
}
