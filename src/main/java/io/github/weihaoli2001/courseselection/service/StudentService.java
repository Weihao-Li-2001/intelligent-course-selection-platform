package io.github.weihaoli2001.courseselection.service;

import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.repository.StudentRepository;

public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student getStudentById(String studentId) {
        return studentRepository.findById(studentId).orElseThrow(() -> new StudentNotFoundException(studentId));
    }
}
