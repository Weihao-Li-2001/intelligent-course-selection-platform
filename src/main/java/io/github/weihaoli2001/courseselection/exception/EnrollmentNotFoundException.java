package io.github.weihaoli2001.courseselection.exception;

public class EnrollmentNotFoundException extends BusinessException {
    public EnrollmentNotFoundException(String studentId, String courseId) {
        super("Student " + studentId + " is not enrolled in course " + courseId);
    }
}
