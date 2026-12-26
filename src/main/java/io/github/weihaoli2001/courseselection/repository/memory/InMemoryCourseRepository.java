package io.github.weihaoli2001.courseselection.repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;

public class InMemoryCourseRepository implements CourseRepository {
    private final Map<String, Course> courses = new LinkedHashMap<>();

    @Override
    public void save(Course course) {
        courses.put(course.getId(), course);
    }

    @Override
    public List<Course> findAll() {
        return List.copyOf(courses.values());
    }

    @Override
    public Optional<Course> findById(String courseId) {
        return Optional.ofNullable(courses.get(courseId));
    }

    @Override
    public boolean deleteById(String courseId) {
        return courses.remove(courseId) != null;
    }
}
