package io.github.weihaoli2001.courseselection.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimeSlot(DayOfWeek day, LocalTime start, LocalTime end) {
    public TimeSlot {
        if (day == null) {
            throw new IllegalArgumentException("Day of the week must not be null.");
        }
        if (start == null) {
            throw new IllegalArgumentException("Start time must not be null.");
        }
        if (end == null) {
            throw new IllegalArgumentException("End time must not be null.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be earlier than end time.");
        }
    }

    public boolean overlapsWith(TimeSlot other) {
        return !(day != other.day || !start.isBefore(other.end) || !other.start.isBefore(end));
    }
}
