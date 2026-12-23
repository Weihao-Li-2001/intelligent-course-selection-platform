package io.github.weihaoli2001.courseselection.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.weihaoli2001.courseselection.model.Enrollment;

public class CsvEnrollmentRepository implements EnrollmentRepository {
    private final Path path;

    private record EnrollmentKey(String studentId, String courseId) {}

    private final Map<EnrollmentKey, Enrollment> enrollments = new LinkedHashMap<>();

    public CsvEnrollmentRepository(Path path) {
        this.path = path;
        loadAll();
    }

    @Override
    public void save(Enrollment enrollment) {
        enrollments.put(new EnrollmentKey(enrollment.getStudentId(), enrollment.getCourseId()), enrollment);
        writeAll();
    }

    @Override
    public boolean deleteByStudentIdAndCourseId(String studentId, String courseId) {
        boolean isRemove = enrollments.remove(new EnrollmentKey(studentId, courseId)) != null;
        if (isRemove) {
            writeAll();
        }
        return isRemove;
    }

    @Override
    public int countByCourseId(String courseId) {
        return (int) enrollments.values().stream().filter(e -> e.getCourseId().equals(courseId)).count();
    }

    @Override
    public List<Enrollment> findByStudentId(String studentId) {
        return enrollments.values().stream().filter(x -> x.getStudentId().equals(studentId)).toList();
    }

    @Override
    public boolean existsByStudentIdAndCourseId(String studentId, String courseId) {
        return enrollments.containsKey(new EnrollmentKey(studentId, courseId));
    }

    private void writeAll() {
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                String line;
                for (Enrollment enrollment : enrollments.values()) {
                    line = enrollment.getStudentId() + "," + enrollment.getCourseId() + ","
                            + enrollment.getEnrolledAt();
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write " + path, e);
        }
    }

    private void loadAll() {
        if (!Files.exists(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 3);
                String studentId = parts[0];
                String courseId = parts[1];
                LocalDateTime enrolledAt = LocalDateTime.parse(parts[2]);
                enrollments.put(new EnrollmentKey(studentId, courseId),
                        new Enrollment(studentId, courseId, enrolledAt));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + path, e);
        }
    }

}
