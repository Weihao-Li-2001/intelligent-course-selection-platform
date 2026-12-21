package io.github.weihaoli2001.courseselection.repository;

import java.util.List;
import java.util.Optional;

import io.github.weihaoli2001.courseselection.model.Course;

public interface CourseRepository {
    void save(Course course);
    List<Course> findAll();
    Optional<Course> findById(String courseId);
    boolean deleteById(String courseId);
}
