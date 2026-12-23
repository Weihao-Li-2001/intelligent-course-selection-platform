package io.github.weihaoli2001.courseselection.exception;

public class TimeConflictException extends BusinessException {
    public TimeConflictException(String courseId, String enrolledCourseId) {
        super("Course " + courseId + " conflicts with enrolled course " + enrolledCourseId);
    }
}
