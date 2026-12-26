package io.github.weihaoli2001.courseselection.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.weihaoli2001.courseselection.exception.CourseNotFoundException;
import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryCourseRepository;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryEnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryStudentRepository;

public class CourseServiceTest {
    private static final LocalDateTime DEFAULT_ENROLLED_AT = LocalDateTime.of(2026, 12, 23, 10, 0);

    private Course cs101;
    private Course ma201;
    private EnrollmentRepository enrollmentRepository;
    private CourseService service;

    @BeforeEach
    void setUp() {
        InMemoryStudentRepository studentRepository = new InMemoryStudentRepository();
        studentRepository.save(new Student("S1", "Alice"));
        studentRepository.save(new Student("S2", "Bob"));

        cs101 = course("CS101", 2);
        ma201 = course("MA201", 30);
        InMemoryCourseRepository courseRepository = new InMemoryCourseRepository();
        courseRepository.save(cs101);
        courseRepository.save(ma201);

        enrollmentRepository = new InMemoryEnrollmentRepository();
        service = new CourseService(studentRepository, courseRepository, enrollmentRepository);
    }

    private static Course course(String id, int capacity) {
        return new Course(id, "Course " + id, 4, capacity, "Lily",
                List.of(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 30))));
    }

    private void saveEnrollment(String studentId, String courseId) {
        enrollmentRepository.save(new Enrollment(studentId, courseId, DEFAULT_ENROLLED_AT));
    }

    @Test
    void findAllCoursesReturnsAllCourses() {
        assertEquals(List.of(cs101, ma201), service.findAllCourses());
    }

    @Test
    void getRemainingSeatsReturnsCapacityWhenNobodyEnrolled() {
        assertEquals(2, service.getRemainingSeats("CS101"));
    }

    @Test
    void getRemainingSeatsChangesAfterEnrollAndDrop() {
        saveEnrollment("S1", "CS101");
        assertEquals(1, service.getRemainingSeats("CS101"));

        enrollmentRepository.deleteByStudentIdAndCourseId("S1", "CS101");
        assertEquals(2, service.getRemainingSeats("CS101"));
    }

    @Test
    void getRemainingSeatsReturnsZeroWhenFull() {
        saveEnrollment("S1", "CS101");
        saveEnrollment("S2", "CS101");

        assertEquals(0, service.getRemainingSeats("CS101"));
    }

    @Test
    void getRemainingSeatsReturnsZeroWhenCapacityDropsBelowEnrolledCount() {
        saveEnrollment("S1", "CS101");
        saveEnrollment("S2", "CS101");
        cs101.setCapacity(1);

        assertEquals(0, service.getRemainingSeats("CS101"));
    }

    @Test
    void getRemainingSeatsIgnoresOtherCourses() {
        saveEnrollment("S1", "MA201");

        assertEquals(2, service.getRemainingSeats("CS101"));
    }

    @Test
    void getRemainingSeatsRejectsUnknownCourse() {
        assertThrows(CourseNotFoundException.class, () -> service.getRemainingSeats("CS999"));
    }

    @Test
    void findEnrolledCoursesReturnsCoursesInEnrollmentOrder() {
        saveEnrollment("S1", "MA201");
        saveEnrollment("S1", "CS101");

        assertEquals(List.of(ma201, cs101), service.findEnrolledCoursesByStudentId("S1"));
    }

    @Test
    void findEnrolledCoursesIgnoresOtherStudents() {
        saveEnrollment("S1", "CS101");
        saveEnrollment("S2", "MA201");

        assertEquals(List.of(cs101), service.findEnrolledCoursesByStudentId("S1"));
    }

    @Test
    void findEnrolledCoursesReturnsEmptyListWhenNothingEnrolled() {
        assertTrue(service.findEnrolledCoursesByStudentId("S1").isEmpty());
    }

    @Test
    void findEnrolledCoursesRejectsUnknownStudent() {
        assertThrows(StudentNotFoundException.class, () -> service.findEnrolledCoursesByStudentId("S9"));
    }
}
