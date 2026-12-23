package io.github.weihaoli2001.courseselection.service;

import java.util.List;

import io.github.weihaoli2001.courseselection.exception.CourseNotFoundException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;

public class CourseService {
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Course> findAllCourses() {
        return courseRepository.findAll();
    }

    public int getRemainingSeats(String courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new CourseNotFoundException(courseId));
        return Math.max(course.getCapacity() - enrollmentRepository.countByCourseId(courseId), 0);
    }
}
