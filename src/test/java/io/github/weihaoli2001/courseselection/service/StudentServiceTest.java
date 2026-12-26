package io.github.weihaoli2001.courseselection.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryStudentRepository;

public class StudentServiceTest {
    private StudentService service;

    @BeforeEach
    void setUp() {
        InMemoryStudentRepository studentRepository = new InMemoryStudentRepository();
        studentRepository.save(new Student("S1", "Alice"));
        studentRepository.save(new Student("S2", "Bob"));
        service = new StudentService(studentRepository);
    }

    @Test
    void getStudentByIdReturnsMatchingStudent() {
        // look up the second student, so an implementation that always returns the first one fails
        assertEquals("Bob", service.getStudentById("S2").getName());
    }

    @Test
    void getStudentByIdRejectsUnknownStudent() {
        assertThrows(StudentNotFoundException.class, () -> service.getStudentById("S9"));
    }
}
