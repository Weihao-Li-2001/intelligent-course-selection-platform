package io.github.weihaoli2001.courseselection.cli;

import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

import io.github.weihaoli2001.courseselection.exception.BusinessException;
import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.service.CourseService;
import io.github.weihaoli2001.courseselection.service.EnrollmentService;
import io.github.weihaoli2001.courseselection.service.StudentService;

public class ConsoleMenu {
    private final Scanner scanner;

    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public ConsoleMenu(StudentService studentService,
            CourseService courseService,
            EnrollmentService enrollmentService,
            Scanner scanner) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            System.out.println("Enter 0 to exit.");
            Optional<Student> result = login();
            if (result.isEmpty()) {
                return; // type 0 to exit
            }
            Student student = result.get();
            System.out.println("Welcome, " + student.getName());
            printMenu();

            runStudentMenu(student);
        }
    }

    private Optional<Student> login() {
        while (true) {
            System.out.print("Student Id: ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return Optional.empty();
            }
            try {
                return Optional.of(studentService.getStudentById(input));
            } catch (StudentNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.print("""
                1. View all courses
                2. My courses
                3. Enroll
                4. Drop
                0. Log out
                """);
    }

    private void runStudentMenu(Student student) {
        while (true) {
            System.out.print("Command: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1" -> viewAllCourses();
                case "2" -> viewMyCourses(student.getId());
                case "3" -> handleEnroll(student.getId());
                case "4" -> handleDrop(student.getId());
                case "0" -> {
                    return;
                }
                default -> System.out.println("Unknown command.");
            }
        }
    }

    private void viewAllCourses() {
        List<Course> courses = courseService.findAllCourses();
        if (courses.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }
        printCourseList(courses);
    }

    private void viewMyCourses(String studentId) {
        List<Course> courses = courseService.findEnrolledCoursesByStudentId(studentId);
        if (courses.isEmpty()) {
            System.out.println("No enrolled courses.");
            return;
        }
        printCourseList(courses);
    }

    private void handleEnroll(String studentId) {
        while (true) {
            System.out.println("Course id (0 to go back): ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return;
            }
            try {
                enrollmentService.enroll(studentId, input);
                System.out.println("Enrolled in " + input);
            } catch (BusinessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void handleDrop(String studentId) {
        while (true) {
            System.out.print("Course id (0 to go back): ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return;
            }
            try {
                enrollmentService.drop(studentId, input);
                System.out.println("Dropped " + input);
            } catch (BusinessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void printCourseList(List<Course> courses) {
        System.out.printf("%-3s %-10s  %-20s  %-15s  %-10s  %-10s  %-10s%n",
                "No.", "Course Id", "Course Name", "Time Slots",
                "Credits", "Capacity", "Remaining");
        int i = 1;
        for (Course course : courses) {
            System.out.println(String.format("%-3s %-10s  %-20s  %-15s  %-10d  %-10d  %-10d",
                    i + ")", course.getId(), course.getName(), formatTimeSlots(course.getTimeSlots()),
                    course.getCredits(), course.getCapacity(), courseService.getRemainingSeats(course.getId())));
            i += 1;
        }
    }

    private String formatTimeSlots(List<TimeSlot> timeSlots) {
        List<String> parts = new ArrayList<>();
        for (TimeSlot timeSlot : timeSlots) {
            String day = timeSlot.day().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            String start = timeSlot.start().toString();
            String end = timeSlot.end().toString();
            parts.add(day + ": " + start + " - " + end);
        }
        return String.join(",", parts);
    }
}
