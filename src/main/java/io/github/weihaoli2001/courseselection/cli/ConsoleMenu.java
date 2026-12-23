package io.github.weihaoli2001.courseselection.cli;

import java.util.Optional;
import java.util.Scanner;

import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.service.StudentService;

public class ConsoleMenu {
    private final Scanner scanner;
    private final StudentService studentService;

    public ConsoleMenu(StudentService studentService, Scanner scanner) {
        this.studentService = studentService;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("Enter 0 to exit.");
        Optional<Student> result = login();
        if (result.isEmpty()) {
            return;
        }
        Student student = result.get();
        System.out.println("Welcome, " + student.getName());
        printMenu();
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
            1. View courses
            2. My courses
            3. Enroll
            4. Drop
            0. Exit
            """);
    }

}
