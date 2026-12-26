package io.github.weihaoli2001.courseselection.repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;

public class InMemoryEnrollmentRepository implements EnrollmentRepository {
    private record EnrollmentKey(String studentId, String courseId) {}
    private final Map<EnrollmentKey, Enrollment> enrollments = new LinkedHashMap<>();
    
    @Override
    public void save(Enrollment enrollment) {
        enrollments.put(new EnrollmentKey(enrollment.getStudentId(), enrollment.getCourseId()), enrollment);
    }

    @Override
    public boolean deleteByStudentIdAndCourseId(String studentId, String courseId) {
        return enrollments.remove(new EnrollmentKey(studentId, courseId)) != null;
    }

    @Override
    public int countByCourseId(String courseId) {
        return (int) enrollments.values().stream().filter(e -> e.getCourseId().equals(courseId)).count();
    }

    @Override
    public List<Enrollment> findByStudentId(String studentId) {
        return enrollments.values().stream().filter(x -> x.getStudentId().equals(studentId)).toList();
    }

    @Override
    public boolean existsByStudentIdAndCourseId(String studentId, String courseId) {
        return enrollments.containsKey(new EnrollmentKey(studentId, courseId));
    }
}
