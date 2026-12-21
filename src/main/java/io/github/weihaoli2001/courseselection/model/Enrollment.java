package io.github.weihaoli2001.courseselection.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Enrollment {
    private final String studentId;
    private final String courseId;
    private final LocalDateTime enrolledAt;

    public Enrollment(String studentId, String courseId, LocalDateTime enrolledAt) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student id must not be blank");
        }
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Course id must not be blank");
        }
        if (enrolledAt == null) {
            throw new IllegalArgumentException("Enrolled time must not be blank");
        }
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrolledAt = enrolledAt;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Enrollment other)) {
            return false;
        }
        return courseId.equals(other.courseId) && studentId.equals(other.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseId);
    }

    @Override
    public String toString() {
        return String.format("Enrollment(studentId: %s, courseId: %s, enrolledAt: %s)", studentId, courseId,
                enrolledAt);
    }
}
