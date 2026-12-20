package io.github.weihaoli2001.courseselection.model;

public class Course {
    private final String id;
    private final String name;
    private final int credits;
    private int capacity;

    private static void validateCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity must be positive");
        }
    }

    public Course(String id, String name, int credits, int capacity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Course id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Course name must not be blank");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Course credits must be positive");
        }
        validateCapacity(capacity);
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.capacity = capacity;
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

    public void setCapacity(int capacity) {
        validateCapacity(capacity);
        this.capacity = capacity;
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
        return String.format("Course(id=%s, name=%s, credits=%d, capacity=%d)", id, name, credits, capacity);
    }
}
