package io.github.weihaoli2001.courseselection.model;

public class Student {
    private final String name;
    private final String id;

    public Student(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("student id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("student name must not be blank");
        }
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Student other)) {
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
        return String.format("Student(id:%s, name:%s)", id, name);
    }
}
