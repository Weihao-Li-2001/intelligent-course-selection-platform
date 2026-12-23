package io.github.weihaoli2001.courseselection.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class CourseTest {
    private static final String DEFAULT_TEACHER = "Lily";
    private static final List<TimeSlot> DEFAULT_TIME_SLOTS = List
            .of(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 30)));

    private static Course course(String id, String name, int credits, int capacity) {
        return new Course(id, name, credits, capacity,
                DEFAULT_TEACHER, DEFAULT_TIME_SLOTS);
    }

    private static Course course(String teacherName, List<TimeSlot> timeSlots) {
        return new Course("CS101", "Data Structure", 4, 30,
                teacherName, timeSlots);
    }

    @Test
    void constructorStoresAllFields() {
        // Arrange, Act, Assert
        Course course = new Course("CS101", "Data Structure", 4, 30, "Lily", DEFAULT_TIME_SLOTS);

        assertEquals("CS101", course.getId());
        assertEquals("Data Structure", course.getName());
        assertEquals(4, course.getCredits());
        assertEquals(30, course.getCapacity());
        assertEquals("Lily", course.getTeacherName());
        assertEquals(DEFAULT_TIME_SLOTS, course.getTimeSlots());
    }

    @Test
    void constructorAcceptsMinimumValues() {
        Course course = course("CS101", "Data Structure", 1, 1);

        assertEquals(1, course.getCredits());
        assertEquals(1, course.getCapacity());
    }

    @Test
    void constructorRejectsNullId() {
        assertThrows(IllegalArgumentException.class, () -> course(null, "Data Structure", 1, 1));
    }

    @Test
    void constructorRejectsEmptyId() {
        assertThrows(IllegalArgumentException.class, () -> course("", "Data Structure", 1, 1));
    }

    @Test
    void constructorRejectsBlankId() {
        assertThrows(IllegalArgumentException.class, () -> course("    ", "Data Structure", 1, 1));
    }

    @Test
    void constructorRejectsNullOrBlankName() {
        assertThrows(IllegalArgumentException.class, () -> course("CS101", "", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> course("CS101", null, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> course("CS101", "   ", 1, 1));
    }

    @Test
    void constructorRejectsNonPositiveCredits() {
        assertThrows(IllegalArgumentException.class, () -> course("CS101", "Data Structure", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> course("CS101", "Data Structure", -1, 1));
    }

    @Test
    void constructorRejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> course("CS101", "Data Structure", 1, 0));
        assertThrows(IllegalArgumentException.class, () -> course("CS101", "Data Structure", 1, -1));
    }

    @Test
    void constructorRejectsNullOrBlankTeacherName() {
        assertThrows(IllegalArgumentException.class, () -> course(null, DEFAULT_TIME_SLOTS));
        assertThrows(IllegalArgumentException.class, () -> course("", DEFAULT_TIME_SLOTS));
        assertThrows(IllegalArgumentException.class, () -> course("   ", DEFAULT_TIME_SLOTS));
    }

    @Test
    void constructorRejectsNullOrEmptyTimeSlots() {
        assertThrows(IllegalArgumentException.class, () -> course("Lily", null));
        assertThrows(IllegalArgumentException.class, () -> course("Lily", List.of()));
    }

    @Test
    void constructorRejectsNullTimeSlotElement() {
        List<TimeSlot> t1 = new ArrayList<>(DEFAULT_TIME_SLOTS);
        t1.add(null);
        assertThrows(NullPointerException.class, () -> course("Lily", t1));
    }

    @Test
    void constructorRejectsNonAdjacentOverlappingTimeSlots() {
        List<TimeSlot> t1 = new ArrayList<>(DEFAULT_TIME_SLOTS);
        t1.add(new TimeSlot(DayOfWeek.TUESDAY, LocalTime.of(8, 10), LocalTime.of(9, 20)));
        // only the 1st and 3rd overlap, so every pair must be checked
        t1.add(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 10), LocalTime.of(9, 20)));
        assertThrows(IllegalArgumentException.class, () -> course("Lily", t1));
    }

    @Test
    void constructorAcceptsMultipleNonOverlappingTimeSlots() {
        List<TimeSlot> t1 = new ArrayList<>(DEFAULT_TIME_SLOTS);
        t1.add(new TimeSlot(DayOfWeek.THURSDAY, LocalTime.of(8, 10), LocalTime.of(9, 20)));
        t1.add(new TimeSlot(DayOfWeek.THURSDAY, LocalTime.of(15, 10), LocalTime.of(16, 20)));
        Course c1 = course("Lily", t1);
        assertEquals(t1, c1.getTimeSlots());
    }

    @Test
    void constructorCopiesTimeSlotsDefensively() {
        List<TimeSlot> t1 = new ArrayList<>(DEFAULT_TIME_SLOTS);
        Course c1 = course("Lily", t1);
        t1.add(new TimeSlot(DayOfWeek.THURSDAY, LocalTime.of(8, 10), LocalTime.of(9, 20)));
        assertEquals(1, c1.getTimeSlots().size());
    }

    @Test
    void getTimeSlotsReturnsUnmodifiableList() {
        List<TimeSlot> t1 = new ArrayList<>(DEFAULT_TIME_SLOTS);
        Course c1 = course("Lily", t1);
        List<TimeSlot> t2 = c1.getTimeSlots();
        assertThrows(UnsupportedOperationException.class,
                () -> t2.add(new TimeSlot(DayOfWeek.THURSDAY, LocalTime.of(8, 10), LocalTime.of(9, 20))));
    }

    @Test
    void setCapacityUpdatesCapacity() {
        Course course = course("CS101", "Data Structure", 1, 1);
        course.setCapacity(10);
        assertEquals(10, course.getCapacity());
    }

    @Test
    void setCapacityRejectsNonPositiveValueAndKeepsOldValue() {
        Course course = course("CS101", "Data Structure", 1, 30);
        assertThrows(IllegalArgumentException.class, () -> course.setCapacity(0));
        assertThrows(IllegalArgumentException.class, () -> course.setCapacity(-1));
        assertEquals(30, course.getCapacity());
    }

    @Test
    void equalsReturnsTrueForSameIdWithDifferentName() {
        Course course1 = course("CS101", "Data Structure 1", 1, 1);
        Course course2 = course("CS101", "Data Structure 2", 12, 12);
        assertTrue(course1.equals(course2));
    }

    @Test
    void equalsReturnsFalseForDifferentId() {
        Course course1 = course("CS101", "Data Structure", 1, 1);
        Course course2 = course("CS102", "Data Structure", 1, 1);
        assertFalse(course1.equals(course2));
    }

    @Test
    void equalsComparesIdByContentNotReference() {
        Course course1 = course("CS101", "Data Structure 1", 1, 1);
        // new String creates a distinct object, so this fails if equals uses ==
        Course course2 = course(new String("CS101"), "Data Structure 2", 12, 12);
        assertTrue(course1.equals(course2));
    }

    @Test
    void hashCodeIsSameForEqualCourses() {
        Course course1 = course("CS101", "Data Structure 1", 1, 1);
        Course course2 = course("CS101", "Data Structure 2", 12, 12);
        assertEquals(course1.hashCode(), course2.hashCode());
    }

    @Test
    void equalsReturnsFalseForNull() {
        Course course1 = course("CS101", "Data Structure", 1, 1);
        assertFalse(course1.equals(null));
    }

    @Test
    void equalsReturnsFalseForDifferentType() {
        Course course1 = course("CS101", "Data Structure", 1, 1);
        assertFalse(course1.equals("CS101"));
    }

    private static TimeSlot slot(DayOfWeek day, int startHour, int endHour) {
        return new TimeSlot(day, LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    @Test
    void conflictsWithReturnsTrueForOverlappingTime() {
        Course course1 = course("Lily", List.of(slot(DayOfWeek.MONDAY, 8, 10)));
        Course course2 = course("Tom", List.of(slot(DayOfWeek.MONDAY, 9, 11)));

        assertTrue(course1.conflictsWith(course2));
        assertTrue(course2.conflictsWith(course1));
    }

    @Test
    void conflictsWithReturnsFalseForSameTimeOnDifferentDays() {
        Course course1 = course("Lily", List.of(slot(DayOfWeek.MONDAY, 8, 10)));
        Course course2 = course("Tom", List.of(slot(DayOfWeek.TUESDAY, 8, 10)));

        assertFalse(course1.conflictsWith(course2));
    }

    @Test
    void conflictsWithReturnsFalseForBackToBackTime() {
        Course course1 = course("Lily", List.of(slot(DayOfWeek.MONDAY, 8, 10)));
        Course course2 = course("Tom", List.of(slot(DayOfWeek.MONDAY, 10, 12)));

        assertFalse(course1.conflictsWith(course2));
    }

    @Test
    void conflictsWithChecksEveryPairOfTimeSlots() {
        // only the last slot of each course overlaps
        Course course1 = course("Lily",
                List.of(slot(DayOfWeek.MONDAY, 8, 10), slot(DayOfWeek.FRIDAY, 8, 10)));
        Course course2 = course("Tom",
                List.of(slot(DayOfWeek.TUESDAY, 8, 10), slot(DayOfWeek.FRIDAY, 9, 11)));

        assertTrue(course1.conflictsWith(course2));
    }
}
