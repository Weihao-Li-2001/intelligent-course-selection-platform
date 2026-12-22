package io.github.weihaoli2001.courseselection.exception;

public class CourseFullException extends BusinessException {
    public CourseFullException(String courseId) {
        super("Course is full: " + courseId);
    }
}
