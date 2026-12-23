package io.github.weihaoli2001.courseselection.model;

import java.util.List;

public class Course {
    private final String id;
    private final String name;
    private final int credits;
    private int capacity;
    private final String teacherName;
    private final List<TimeSlot> timeSlots;

    private static void validateCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity must be positive");
        }
    }

    public Course(String id, String name, int credits, int capacity,
            String teacherName, List<TimeSlot> timeSlots) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Course id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Course name must not be blank");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Course credits must be positive");
        }
        if (teacherName == null || teacherName.isBlank()) {
            throw new IllegalArgumentException("Teacher name must not be blank");
        }
        if (timeSlots == null || timeSlots.isEmpty()) {
            throw new IllegalArgumentException("Course must have at least one time slot");
        }
        for (int i = 0; i < timeSlots.size(); i++) {
            for (int j = i + 1; j < timeSlots.size(); j++) {
                if (timeSlots.get(i).overlapsWith(timeSlots.get(j))) {
                    throw new IllegalArgumentException("Course must not have overlapping time slots");
                }
            }
        }
        validateCapacity(capacity);
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.capacity = capacity;
        this.teacherName = teacherName;
        this.timeSlots = List.copyOf(timeSlots);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public List<TimeSlot> getTimeSlots() {
        return timeSlots;
    }

    public void setCapacity(int capacity) {
        validateCapacity(capacity);
        this.capacity = capacity;
    }

    public boolean conflictsWith(Course other) {
        for (TimeSlot timeSlotA : timeSlots) {
            for (TimeSlot timeSlotB : other.getTimeSlots()) {
                if (timeSlotA.overlapsWith(timeSlotB)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Course other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("Course(id=%s, name=%s, credits=%d, capacity=%d, teacherName=%s, timeSlots=%s)",
                id, name, credits, capacity, teacherName, timeSlots);
    }
}
