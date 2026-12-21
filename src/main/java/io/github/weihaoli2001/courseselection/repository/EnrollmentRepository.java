package io.github.weihaoli2001.courseselection.repository;
import java.util.List;

import io.github.weihaoli2001.courseselection.model.Enrollment;

public interface EnrollmentRepository {
    void save(Enrollment enrollment);
    boolean deleteByStudentIdAndCourseId(String studentId, String courseId);
    int countByCourseId(String courseId);
    List<Enrollment> findByStudentId(String studentId);
    boolean existsByStudentIdAndCourseId(String studentId, String courseId);
}
