package io.github.weihaoli2001.courseselection.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.weihaoli2001.courseselection.exception.CourseFullException;
import io.github.weihaoli2001.courseselection.exception.CourseNotFoundException;
import io.github.weihaoli2001.courseselection.exception.CreditLimitExceededException;
import io.github.weihaoli2001.courseselection.exception.DuplicateEnrollmentException;
import io.github.weihaoli2001.courseselection.exception.EnrollmentNotFoundException;
import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.exception.TimeConflictException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryCourseRepository;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryEnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryStudentRepository;

public class EnrollmentServiceTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 10, 0);
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private EnrollmentRepository enrollmentRepository;
    private EnrollmentService service;

    // CS101 has only 2 seats. PH301 meets at the same time as CS101; MA201 conflicts with neither.
    @BeforeEach
    void setUp() {
        InMemoryStudentRepository studentRepository = new InMemoryStudentRepository();
        studentRepository.save(new Student("S1", "Alice"));
        studentRepository.save(new Student("S2", "Bob"));
        studentRepository.save(new Student("S3", "Carol"));

        InMemoryCourseRepository courseRepository = new InMemoryCourseRepository();
        courseRepository.save(course("CS101", 2, DayOfWeek.MONDAY));
        courseRepository.save(course("MA201", 30, DayOfWeek.TUESDAY));
        courseRepository.save(course("PH301", 30, DayOfWeek.MONDAY));
        // credit limit is 40: BIG1 + BIG2 reach it exactly, SMALL goes over by one
        courseRepository.save(course("BIG1", 20, 30, DayOfWeek.WEDNESDAY));
        courseRepository.save(course("BIG2", 20, 30, DayOfWeek.THURSDAY));
        courseRepository.save(course("SMALL", 1, 30, DayOfWeek.FRIDAY));

        enrollmentRepository = new InMemoryEnrollmentRepository();
        service = new EnrollmentService(studentRepository, courseRepository, enrollmentRepository, FIXED_CLOCK);
    }

    private static Course course(String id, int capacity, DayOfWeek day) {
        return course(id, 4, capacity, day);
    }

    private static Course course(String id, int credits, int capacity, DayOfWeek day) {
        return new Course(id, "Course " + id, credits, capacity, "Lily",
                List.of(new TimeSlot(day, LocalTime.of(8, 0), LocalTime.of(9, 30))));
    }

    @Test
    void enrollSavesEnrollmentWithCurrentTime() {
        service.enroll("S1", "CS101");

        List<Enrollment> result = enrollmentRepository.findByStudentId("S1");
        assertEquals(1, result.size());
        assertEquals("CS101", result.get(0).getCourseId());
        assertEquals(NOW, result.get(0).getEnrolledAt());
    }

    @Test
    void enrollAllowsSameStudentInDifferentCourses() {
        service.enroll("S1", "CS101");
        service.enroll("S1", "MA201");

        assertEquals(2, enrollmentRepository.findByStudentId("S1").size());
    }

    @Test
    void enrollRejectsUnknownStudent() {
        assertThrows(StudentNotFoundException.class, () -> service.enroll("S9", "CS101"));

        assertEquals(0, enrollmentRepository.countByCourseId("CS101"));
    }

    @Test
    void enrollRejectsUnknownCourse() {
        assertThrows(CourseNotFoundException.class, () -> service.enroll("S1", "CS999"));

        assertTrue(enrollmentRepository.findByStudentId("S1").isEmpty());
    }

    @Test
    void enrollRejectsDuplicateAndKeepsOriginalEnrollment() {
        LocalDateTime earlier = NOW.minusDays(1);
        enrollmentRepository.save(new Enrollment("S1", "CS101", earlier));

        assertThrows(DuplicateEnrollmentException.class, () -> service.enroll("S1", "CS101"));

        List<Enrollment> result = enrollmentRepository.findByStudentId("S1");
        assertEquals(1, result.size());
        // save would overwrite the record, so an unchanged time proves it was not called
        assertEquals(earlier, result.get(0).getEnrolledAt());
    }

    @Test
    void enrollAllowsTakingTheLastSeat() {
        service.enroll("S1", "CS101");
        service.enroll("S2", "CS101");

        assertEquals(2, enrollmentRepository.countByCourseId("CS101"));
    }

    @Test
    void enrollRejectsWhenCourseIsFull() {
        service.enroll("S1", "CS101");
        service.enroll("S2", "CS101");

        assertThrows(CourseFullException.class, () -> service.enroll("S3", "CS101"));

        assertEquals(2, enrollmentRepository.countByCourseId("CS101"));
        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId("S3", "CS101"));
    }

    @Test
    void enrollReportsDuplicateBeforeFull() {
        service.enroll("S1", "CS101");
        service.enroll("S2", "CS101");

        assertThrows(DuplicateEnrollmentException.class, () -> service.enroll("S1", "CS101"));
    }

    @Test
    void enrollRejectsTimeConflict() {
        service.enroll("S1", "CS101");

        assertThrows(TimeConflictException.class, () -> service.enroll("S1", "PH301"));

        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId("S1", "PH301"));
    }

    @Test
    void enrollChecksConflictWithEveryEnrolledCourse() {
        // only the second enrolled course conflicts with PH301
        service.enroll("S1", "MA201");
        service.enroll("S1", "CS101");

        assertThrows(TimeConflictException.class, () -> service.enroll("S1", "PH301"));
    }

    @Test
    void enrollIgnoresConflictWithOtherStudentsCourses() {
        service.enroll("S2", "CS101");

        service.enroll("S1", "PH301");

        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId("S1", "PH301"));
    }

    @Test
    void enrollAllowsReachingCreditLimitExactly() {
        service.enroll("S1", "BIG1");
        service.enroll("S1", "BIG2");

        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId("S1", "BIG2"));
    }

    @Test
    void enrollRejectsWhenCreditLimitExceeded() {
        service.enroll("S1", "BIG1");
        service.enroll("S1", "BIG2");

        assertThrows(CreditLimitExceededException.class, () -> service.enroll("S1", "SMALL"));

        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId("S1", "SMALL"));
    }

    @Test
    void dropRemovesEnrollment() {
        service.enroll("S1", "CS101");

        service.drop("S1", "CS101");

        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId("S1", "CS101"));
    }

    @Test
    void dropRejectsWhenNotEnrolled() {
        service.enroll("S1", "CS101");

        assertThrows(EnrollmentNotFoundException.class, () -> service.drop("S1", "MA201"));

        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId("S1", "CS101"));
    }

    @Test
    void dropKeepsOtherEnrollments() {
        service.enroll("S1", "CS101");
        service.enroll("S1", "MA201");
        service.enroll("S2", "CS101");

        service.drop("S1", "CS101");

        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId("S1", "MA201"));
        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId("S2", "CS101"));
    }

    @Test
    void dropFreesSeatForAnotherStudent() {
        service.enroll("S1", "CS101");
        service.enroll("S2", "CS101");
        assertThrows(CourseFullException.class, () -> service.enroll("S3", "CS101"));

        service.drop("S1", "CS101");
        service.enroll("S3", "CS101");

        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId("S3", "CS101"));
    }
}
