package io.github.weihaoli2001.courseselection.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class CourseTest {
    @Test
    void constructorStoresAllFields() {
        // Arrange, Act, Assert
        Course course = new Course("CS101", "Data Structure", 4, 30);

        assertEquals("CS101", course.getId());
        assertEquals("Data Structure", course.getName());
        assertEquals(4, course.getCredits());
        assertEquals(30, course.getCapacity());
    }

    @Test
    void constructorAcceptsMinimumValues() {
        Course course = new Course("CS101", "Data Structure", 1, 1);

        assertEquals(1, course.getCredits());
        assertEquals(1, course.getCapacity());
    }

    @Test
    void constructorRejectsNullId() {
        assertThrows(IllegalArgumentException.class, () -> new Course(null, "Data Structure", 1, 1));
    }

    @Test
    void constructorRejectsEmptyId() {
        assertThrows(IllegalArgumentException.class, () -> new Course("", "Data Structure", 1, 1));
    }

    @Test
    void constructorRejectsBlankId() {
        assertThrows(IllegalArgumentException.class, () -> new Course("    ", "Data Structure", 1, 1));
    }

    @Test
    void constructorRejectsNullOrBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", null, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "   ", 1, 1));
    }

    @Test
    void constructorRejectsNonPositiveCredits() {
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Data Structure", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Data Structure", -1, 1));
    }

    @Test
    void constructorRejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Data Structure", 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Data Structure", 1, -1));
    }

    @Test
    void setCapacityUpdatesCapacity() {
        Course course = new Course("CS101", "Data Structure", 1, 1);
        course.setCapacity(10);
        assertEquals(10, course.getCapacity());
    }

    @Test
    void setCapacityRejectsNonPositiveValueAndKeepsOldValue() {
        Course course = new Course("CS101", "Data Structure", 1, 30);
        assertThrows(IllegalArgumentException.class, () -> course.setCapacity(0));
        assertThrows(IllegalArgumentException.class, () -> course.setCapacity(-1));
        assertEquals(30, course.getCapacity());
    }

    @Test
    void equalsReturnsTrueForSameIdWithDifferentName() {
        Course course1 = new Course("CS101", "Data Structure 1", 1, 1); 
        Course course2 = new Course("CS101", "Data Structure 2", 12, 12);
        assertTrue(course1.equals(course2));
    }

    @Test
    void equalsReturnsFalseForDifferentId() {
        Course course1 = new Course("CS101", "Data Structure", 1, 1); 
        Course course2 = new Course("CS102", "Data Structure", 1, 1);
        assertFalse(course1.equals(course2));
    }

    @Test
    void equalsComparesIdByContentNotReference() {
        Course course1 = new Course("CS101", "Data Structure 1", 1, 1); 
        // new String creates a distinct object, so this fails if equals uses ==
        Course course2 = new Course(new String("CS101"), "Data Structure 2", 12, 12);
        assertTrue(course1.equals(course2));
    }

    @Test
    void hashCodeIsSameForEqualCourses() {
        Course course1 = new Course("CS101", "Data Structure 1", 1, 1); 
        Course course2 = new Course("CS101", "Data Structure 2", 12, 12);
        assertEquals(course1.hashCode(), course2.hashCode());
    }

    @Test
    void equalsReturnsFalseForNull() {
        Course course1 = new Course("CS101", "Data Structure", 1, 1); 
        assertFalse(course1.equals(null));
    }

    @Test
    void equalsReturnsFalseForDifferentType() {
        Course course1 = new Course("CS101", "Data Structure", 1, 1); 
        assertFalse(course1.equals("CS101"));
    }
}
