package io.github.weihaoli2001.courseselection.repository;

import java.util.List;
import java.util.Optional;

import io.github.weihaoli2001.courseselection.model.Student;

public interface StudentRepository {
    void save(Student student);
    Optional<Student> findById(String studentId);
    List<Student> findAll();
}
