package io.github.weihaoli2001.courseselection.repository.csv;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.EnrollmentRepository;

public class CsvEnrollmentRepository implements EnrollmentRepository {
    private final Path path;

    private record EnrollmentKey(String studentId, String courseId) {
    }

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
        int lineNumber = 1;
        String line = "";
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length != 3) {
                    throw new IllegalStateException(invalidLineMessage(lineNumber, line));
                }
                String studentId = parts[0];
                String courseId = parts[1];
                LocalDateTime enrolledAt = LocalDateTime.parse(parts[2]);
                EnrollmentKey enrollmentKey = new EnrollmentKey(studentId, courseId);
                if (enrollments.containsKey(enrollmentKey)) {
                    throw new IllegalStateException(invalidLineMessage(lineNumber, line));
                }
                enrollments.put(enrollmentKey,
                        new Enrollment(studentId, courseId, enrolledAt));
                lineNumber += 1;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + path, e);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalStateException(invalidLineMessage(lineNumber, line), e);
        }
    }

    private String invalidLineMessage(int lineNumber, String line) {
        return "Invalid line " + lineNumber + " in " + path + ": " + line;
    }
}
