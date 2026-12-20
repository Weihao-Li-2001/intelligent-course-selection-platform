package io.github.weihaoli2001.courseselection.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

public class TimeSlotTest {
    private static TimeSlot monday(String start, String end) {
        return new TimeSlot(DayOfWeek.MONDAY, LocalTime.parse(start), LocalTime.parse(end));
    }

    @Test
    void constructorStoresAllFields() {
        TimeSlot ts = monday("08:00", "09:30");
        assertEquals(DayOfWeek.MONDAY, ts.day());
        assertEquals(LocalTime.of(8, 0), ts.start());
        assertEquals(LocalTime.of(9, 30), ts.end());
    }

    @Test
    void constructorRejectsNullDay() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(null, LocalTime.of(8, 0), LocalTime.of(9, 30)));
    }

    @Test
    void constructorRejectsNullStart() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(DayOfWeek.MONDAY, null, LocalTime.of(9, 30)));
    }

    @Test
    void constructorRejectsNullEnd() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 0), null));
    }

    @Test
    void constructorRejectsEndBeforeStart() {
        assertThrows(IllegalArgumentException.class, () -> monday("08:00", "07:30"));
    }

    @Test
    void constructorRejectsEndEqualToStart() {
        assertThrows(IllegalArgumentException.class, () -> monday("08:00", "08:00"));
    }

    @Test
    void overlapsWithReturnsFalseForAdjacentSlots() {
        TimeSlot t1 = monday("08:00", "09:30");
        TimeSlot t2 = monday("09:30", "10:30");
        assertFalse(t1.overlapsWith(t2));
        assertFalse(t2.overlapsWith(t1));
    }

    @Test
    void overlapsWithReturnsFalseForSeparateSlots() {
        TimeSlot t1 = monday("08:00", "09:30");
        TimeSlot t2 = monday("09:40", "10:30");
        assertFalse(t1.overlapsWith(t2));
        assertFalse(t2.overlapsWith(t1));
    }

    @Test
    void overlapsWithReturnsTrueForPartialOverlap() {
        TimeSlot t1 = monday("08:00", "09:30");
        TimeSlot t2 = monday("09:20", "10:30");
        assertTrue(t1.overlapsWith(t2));
        assertTrue(t2.overlapsWith(t1));
    }

    @Test
    void overlapsWithReturnsFalseForDifferentDays() {
        TimeSlot t1 = monday("08:00", "09:30");
        TimeSlot t2 = new TimeSlot(DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 30));
        assertFalse(t1.overlapsWith(t2));
        assertFalse(t2.overlapsWith(t1));
    }

    @Test
    void overlapsWithReturnsTrueWhenOneContainsOther() {
        TimeSlot t1 = monday("08:00", "09:30");
        TimeSlot t2 = monday("08:20", "09:20");
        assertTrue(t1.overlapsWith(t2));
        assertTrue(t2.overlapsWith(t1));
    }

    @Test
    void overlapsWithReturnsTrueForIdenticalSlots() {
        TimeSlot t1 = monday("08:00", "09:30");
        TimeSlot t2 = monday("08:00", "09:30");
        assertTrue(t1.overlapsWith(t2));
        assertTrue(t2.overlapsWith(t1));
    }
}
