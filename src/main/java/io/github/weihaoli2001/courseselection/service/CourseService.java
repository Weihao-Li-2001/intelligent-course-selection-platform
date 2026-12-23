package io.github.weihaoli2001.courseselection.service;

import java.util.List;

import io.github.weihaoli2001.courseselection.exception.CourseNotFoundException;
import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.StudentRepository;

public class CourseService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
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

    public List<Course> findEnrolledCoursesByStudentId(String studentId) {
        studentRepository.findById(studentId).orElseThrow(() -> new StudentNotFoundException(studentId));
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(Enrollment::getCourseId)
                .map(courseId -> courseRepository.findById(courseId)
                        .orElseThrow(() -> new CourseNotFoundException(courseId)))
                .toList();
    }
}
