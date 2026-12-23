package io.github.weihaoli2001.courseselection;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;
import io.github.weihaoli2001.courseselection.repository.StudentRepository;
import io.github.weihaoli2001.courseselection.service.EnrollmentService;

/**
 * Sample data for the console demo. Logged in as S001, every enrollment failure can be triggered:
 * duplicate (enroll in CS101 twice), full (CS107), time conflict (CS101, then CS102),
 * credit limit (CS101, CS103, CS104 and CS105 reach 40 credits, then CS106).
 */
public class DemoData {
    private DemoData() {
    }

    public static void loadStudents(StudentRepository studentRepository) {
        studentRepository.save(new Student("S001", "Alice"));
        studentRepository.save(new Student("S002", "Bob"));
        studentRepository.save(new Student("S003", "Carol"));
    }

    public static void loadCourses(CourseRepository courseRepository) {
        courseRepository.save(new Course("CS101", "Java Programming", 10, 30, "Dr. Smith",
                List.of(slot(DayOfWeek.MONDAY, 9, 11))));
        courseRepository.save(new Course("CS102", "Database Systems", 10, 30, "Dr. Brown",
                List.of(slot(DayOfWeek.MONDAY, 10, 12))));
        courseRepository.save(new Course("CS103", "Algorithms", 10, 30, "Dr. Miller",
                List.of(slot(DayOfWeek.TUESDAY, 9, 11))));
        courseRepository.save(new Course("CS104", "Operating Systems", 10, 30, "Dr. Davis",
                List.of(slot(DayOfWeek.WEDNESDAY, 9, 11))));
        courseRepository.save(new Course("CS105", "Computer Networks", 10, 30, "Dr. Wilson",
                List.of(slot(DayOfWeek.THURSDAY, 9, 11))));
        courseRepository.save(new Course("CS106", "Software Engineering", 5, 30, "Dr. Taylor",
                List.of(slot(DayOfWeek.FRIDAY, 9, 11))));
        courseRepository.save(new Course("CS107", "Machine Learning", 5, 2, "Dr. Clark",
                List.of(slot(DayOfWeek.FRIDAY, 14, 16))));
    }

    /** Fills CS107 to capacity. Students and courses must be loaded first. */
    public static void loadEnrollments(EnrollmentService enrollmentService) {
        enrollmentService.enroll("S002", "CS107");
        enrollmentService.enroll("S003", "CS107");
    }

    private static TimeSlot slot(DayOfWeek day, int startHour, int endHour) {
        return new TimeSlot(day, LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }
}
