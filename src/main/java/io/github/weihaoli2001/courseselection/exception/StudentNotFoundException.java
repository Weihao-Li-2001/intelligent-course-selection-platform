package io.github.weihaoli2001.courseselection.exception;

public class StudentNotFoundException extends BusinessException {
    public StudentNotFoundException(String studentId) {
        super("Student not Found: " + studentId);
    }
}
