package io.github.weihaoli2001.courseselection.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

public class EnrollmentTest {
    private static final LocalDateTime DEFAULT_ENROLLED_AT = LocalDateTime.of(2026, 12, 4, 8, 30);

    @Test
    void constructorStoresAllFields() {
        Enrollment e = new Enrollment("1952615", "CS101", DEFAULT_ENROLLED_AT);
        assertEquals("1952615", e.getStudentId());
        assertEquals("CS101", e.getCourseId());
        assertEquals(DEFAULT_ENROLLED_AT, e.getEnrolledAt());
    }

    @Test
    void constructorRejectsNullOrBlankStudentId() {
        assertThrows(IllegalArgumentException.class, () -> new Enrollment("", "CS101", DEFAULT_ENROLLED_AT));
        assertThrows(IllegalArgumentException.class, () -> new Enrollment("   ", "CS101", DEFAULT_ENROLLED_AT));
        assertThrows(IllegalArgumentException.class, () -> new Enrollment(null, "CS101", DEFAULT_ENROLLED_AT));
    }

    @Test
    void constructorRejectsNullOrBlankCourseId() {
        assertThrows(IllegalArgumentException.class, () -> new Enrollment("1952615", "", DEFAULT_ENROLLED_AT));
        assertThrows(IllegalArgumentException.class, () -> new Enrollment("1952615", "   ", DEFAULT_ENROLLED_AT));
        assertThrows(IllegalArgumentException.class, () -> new Enrollment("1952615", null, DEFAULT_ENROLLED_AT));
    }

    @Test
    void constructorRejectsNullEnrolledAt() {
        assertThrows(IllegalArgumentException.class, () -> new Enrollment("1952615", "CS101", null));
    }

    @Test
    void equalsReturnsTrueForSameStudentIdAndCourseId() {
        Enrollment e1 = new Enrollment("1952615", "CS101", DEFAULT_ENROLLED_AT);
        Enrollment e2 = new Enrollment(new String("1952615"), new String("CS101"), LocalDateTime.of(2026, 12, 5, 8, 30));
        assertTrue(e1.equals(e2));
    }

    @Test
    void equalsReturnsFalseForDifferentStudentId() {
        Enrollment e1 = new Enrollment("1952617", "CS101", DEFAULT_ENROLLED_AT);
        Enrollment e2 = new Enrollment("1952615", "CS101", DEFAULT_ENROLLED_AT);
        assertFalse(e1.equals(e2));
    }

    @Test
    void equalsReturnsFalseForDifferentCourseId() {
        Enrollment e1 = new Enrollment("1952615", "CS102", DEFAULT_ENROLLED_AT);
        Enrollment e2 = new Enrollment("1952615", "CS101", DEFAULT_ENROLLED_AT);
        assertFalse(e1.equals(e2));
    }

    @Test
    void equalsReturnsFalseForNull() {
        Enrollment e1 = new Enrollment("1952615", "CS102", DEFAULT_ENROLLED_AT);
        assertFalse(e1.equals(null));
    }

    @Test
    void equalsReturnsFalseForDifferentType() {
        Enrollment e1 = new Enrollment("1952615", "CS102", DEFAULT_ENROLLED_AT);
        assertFalse(e1.equals(1));
    }

    @Test
    void hashCodeReturnsSameValueForEqualEnrollment() {
        Enrollment e1 = new Enrollment("1952615", "CS101", DEFAULT_ENROLLED_AT);
        Enrollment e2 = new Enrollment("1952615", "CS101", LocalDateTime.of(2026, 12, 5, 8, 30));
        assertEquals(e1.hashCode(), e2.hashCode());
    }
}
