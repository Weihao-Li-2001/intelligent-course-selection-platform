package io.github.weihaoli2001.courseselection.exception;

public class DuplicateEnrollmentException extends BusinessException {
    public DuplicateEnrollmentException(String studentId, String courseId) {
        super("Student: " + studentId + " is already enrolled in course: " + courseId);
    }
}
