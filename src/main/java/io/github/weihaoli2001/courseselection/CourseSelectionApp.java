package io.github.weihaoli2001.courseselection;

import java.time.Clock;
import java.util.Scanner;

import io.github.weihaoli2001.courseselection.cli.ConsoleMenu;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.InMemoryCourseRepository;
import io.github.weihaoli2001.courseselection.repository.InMemoryEnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.InMemoryStudentRepository;
import io.github.weihaoli2001.courseselection.repository.StudentRepository;
import io.github.weihaoli2001.courseselection.service.CourseService;
import io.github.weihaoli2001.courseselection.service.EnrollmentService;
import io.github.weihaoli2001.courseselection.service.StudentService;

public class CourseSelectionApp {
    public static void main(String[] args) {
        StudentRepository studentRepository = new InMemoryStudentRepository();
        CourseRepository courseRepository = new InMemoryCourseRepository();
        EnrollmentRepository enrollmentRepository = new InMemoryEnrollmentRepository();
        Clock clock = Clock.systemDefaultZone();
        Scanner scanner = new Scanner(System.in);

        DemoData.loadStudents(studentRepository);
        DemoData.loadCourses(courseRepository);

        StudentService studentService = new StudentService(studentRepository);
        CourseService courseService = new CourseService(studentRepository, courseRepository, enrollmentRepository);
        EnrollmentService enrollmentService = new EnrollmentService(studentRepository, courseRepository,
                enrollmentRepository, clock);

        DemoData.loadEnrollments(enrollmentService);

        ConsoleMenu consoleMenu = new ConsoleMenu(studentService, courseService, enrollmentService, scanner);
        consoleMenu.run();
    }
}
