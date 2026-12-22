package io.github.weihaoli2001.courseselection.exception;

public class CourseNotFoundException extends BusinessException {
    public CourseNotFoundException(String courseId) {
        super("Course not found: " + courseId);
    }
}
