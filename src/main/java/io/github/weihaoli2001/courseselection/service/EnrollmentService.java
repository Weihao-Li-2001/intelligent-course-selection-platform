package io.github.weihaoli2001.courseselection.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import io.github.weihaoli2001.courseselection.exception.CourseFullException;
import io.github.weihaoli2001.courseselection.exception.CourseNotFoundException;
import io.github.weihaoli2001.courseselection.exception.CreditLimitExceededException;
import io.github.weihaoli2001.courseselection.exception.DuplicateEnrollmentException;
import io.github.weihaoli2001.courseselection.exception.EnrollmentNotFoundException;
import io.github.weihaoli2001.courseselection.exception.StudentNotFoundException;
import io.github.weihaoli2001.courseselection.exception.TimeConflictException;
import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;
import io.github.weihaoli2001.courseselection.repository.StudentRepository;

public class EnrollmentService {
    private static final int MAX_CREDITS = 40;
    
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final Clock clock;

    public EnrollmentService(StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            Clock clock) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.clock = clock;
    }

    public void enroll(String studentId, String courseId) {
        studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEnrollmentException(studentId, courseId);
        }

        if (enrollmentRepository.countByCourseId(courseId) >= course.getCapacity()) {
            throw new CourseFullException(courseId);
        }

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);

        int totalCredits = 0;
        for (Enrollment enrollment : enrollments) {
            String enrolledCourseId = enrollment.getCourseId();
            Course enrolledCourse = courseRepository.findById(enrolledCourseId)
                    .orElseThrow(() -> new CourseNotFoundException(enrolledCourseId));
            if (enrolledCourse.conflictsWith(course)) {
                throw new TimeConflictException(courseId, enrolledCourseId);
            }
            totalCredits += enrolledCourse.getCredits();
        }
        totalCredits += course.getCredits();
        if (totalCredits > MAX_CREDITS) {
            throw new CreditLimitExceededException(studentId, totalCredits, MAX_CREDITS);
        }
        enrollmentRepository.save(new Enrollment(studentId, courseId, LocalDateTime.now(clock)));
    }

    public void drop(String studentId, String courseId) {
        if (!enrollmentRepository.deleteByStudentIdAndCourseId(studentId, courseId)) {
            throw new EnrollmentNotFoundException(studentId, courseId);
        }
    }
}
