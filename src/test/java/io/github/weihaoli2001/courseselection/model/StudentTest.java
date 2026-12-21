package io.github.weihaoli2001.courseselection.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class StudentTest {
    private Student student(String id, String name) {
        return new Student(id, name);
    }
    
    @Test
    void constructorStoresAllFields() {
        Student a = new Student("1952615", "Viktor");
        assertEquals("1952615", a.getId());
        assertEquals("Viktor", a.getName());        
    }

    @Test
    void constructorRejectsNullOrBlankId() {
        assertThrows(IllegalArgumentException.class, () -> student(null, "Viktor"));
        assertThrows(IllegalArgumentException.class, () -> student("  ", "Viktor"));
        assertThrows(IllegalArgumentException.class, () -> student("", "Viktor"));
    }

    @Test
    void constructorRejectsNullOrBlankName() {
        assertThrows(IllegalArgumentException.class, () -> student("1952615", ""));
        assertThrows(IllegalArgumentException.class, () -> student("1952615", "   "));
        assertThrows(IllegalArgumentException.class, () -> student("1952615", null));
    }

    @Test
    void equalsReturnsTrueForSameReference() {
        Student a = student("1952615", "Viktor");
        assertTrue(a.equals(a));
    }

    @Test
    void equalsReturnsTrueForSameIdWithDifferentName() {
        Student a = student("1952615", "Viktor");
        Student b = student("1952615", "Billy");
        assertTrue(b.equals(a));
    }

    @Test
    void equalsReturnsFalseForDifferentId() {
        Student a = student("1952615", "Viktor");
        Student b = student("1952617", "Viktor");
        assertFalse(b.equals(a));
    }

    @Test
    void equalsReturnsFalseForDifferentType() {
        Student a = student("1952615", "Viktor");
        assertFalse(a.equals("1952615"));
    }

    @Test
    void equalsReturnsFalseForNull() {
        Student a = student("1952615", "Viktor");
        assertFalse(a.equals(null));
    }

    @Test
    void equalsComparesIdByContentNotReference() {
        Student a = student("1952615", "Viktor");
        Student b = student(new String("1952615"), "Billy");
        assertTrue(a.equals(b));
    }

    @Test
    void hashCodeReturnsSameForEqualStudent() {
        Student a = student("1952615", "Viktor");
        Student b = student("1952615", "Billy");
        assertEquals(a.hashCode(), b.hashCode());
    }
}
