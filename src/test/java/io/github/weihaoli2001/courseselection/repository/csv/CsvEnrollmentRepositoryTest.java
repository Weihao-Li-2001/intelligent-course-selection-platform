package io.github.weihaoli2001.courseselection.repository.csv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.github.weihaoli2001.courseselection.model.Enrollment;
import io.github.weihaoli2001.courseselection.repository.csv.CsvEnrollmentRepository;

public class CsvEnrollmentRepositoryTest {
    private static final LocalDateTime DEFAULT_ENROLLED_AT = LocalDateTime.of(2026, 12, 4, 8, 30);
    private static final String VALID_LINE = "S1,CS101,2026-12-04T08:30";

    // JUnit creates a new folder for each test and deletes it afterwards
    @TempDir
    Path tempDir;

    private Path file;

    private static Enrollment enrollment(String studentId, String courseId) {
        return new Enrollment(studentId, courseId, DEFAULT_ENROLLED_AT);
    }

    @BeforeEach
    void setUp() {
        // the data folder does not exist yet, as on a real first run
        file = tempDir.resolve("data").resolve("enrollments.csv");
    }

    private void writeFile(String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    /** Writes a valid first line and the given second line, then expects loading to fail on line 2. */
    private void assertSecondLineIsRejected(String secondLine) throws IOException {
        String content = VALID_LINE + "\n" + secondLine + "\n";
        writeFile(content);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> new CsvEnrollmentRepository(file));

        assertEquals("Invalid line 2 in " + file + ": " + secondLine, e.getMessage());
        assertEquals(content, Files.readString(file));
    }

    @Test
    void savedEnrollmentsAreLoadedByNewRepository() {
        LocalDateTime preciseTime = LocalDateTime.of(2026, 12, 4, 8, 30, 15, 123456789);
        CsvEnrollmentRepository repo = new CsvEnrollmentRepository(file);
        repo.save(new Enrollment("S1", "CS101", preciseTime));
        repo.save(enrollment("S1", "MA201"));
        repo.save(enrollment("S2", "CS101"));

        CsvEnrollmentRepository reloaded = new CsvEnrollmentRepository(file);

        List<Enrollment> result = reloaded.findByStudentId("S1");
        assertEquals(List.of(enrollment("S1", "CS101"), enrollment("S1", "MA201")), result);
        // equals ignores enrolledAt, so check it explicitly
        assertEquals(preciseTime, result.get(0).getEnrolledAt());
        assertEquals(2, reloaded.countByCourseId("CS101"));
    }

    @Test
    void deletedEnrollmentIsNotLoadedByNewRepository() {
        CsvEnrollmentRepository repo = new CsvEnrollmentRepository(file);
        repo.save(enrollment("S1", "CS101"));
        repo.save(enrollment("S2", "CS101"));

        assertTrue(repo.deleteByStudentIdAndCourseId("S1", "CS101"));

        CsvEnrollmentRepository reloaded = new CsvEnrollmentRepository(file);
        assertFalse(reloaded.existsByStudentIdAndCourseId("S1", "CS101"));
        assertTrue(reloaded.existsByStudentIdAndCourseId("S2", "CS101"));
    }

    @Test
    void deleteReturnsFalseWhenNotExists() {
        CsvEnrollmentRepository repo = new CsvEnrollmentRepository(file);
        repo.save(enrollment("S1", "CS101"));

        assertFalse(repo.deleteByStudentIdAndCourseId("S1", "MA201"));
        assertEquals(1, new CsvEnrollmentRepository(file).countByCourseId("CS101"));
    }

    @Test
    void fileIsKeptAfterLastEnrollmentIsDeleted() {
        CsvEnrollmentRepository repo = new CsvEnrollmentRepository(file);
        repo.save(enrollment("S1", "CS101"));
        repo.deleteByStudentIdAndCourseId("S1", "CS101");

        // a missing file means first run, which would load the demo enrollments again
        assertTrue(Files.exists(file));
        assertEquals(0, new CsvEnrollmentRepository(file).countByCourseId("CS101"));
    }

    @Test
    void repositoryIsEmptyWhenFileDoesNotExist() {
        CsvEnrollmentRepository repo = new CsvEnrollmentRepository(file);

        assertTrue(repo.findByStudentId("S1").isEmpty());
        assertEquals(0, repo.countByCourseId("CS101"));
    }

    @Test
    void loadRejectsLineWithMissingColumn() throws IOException {
        assertSecondLineIsRejected("S2,CS101");
    }

    @Test
    void loadRejectsLineWithExtraColumn() throws IOException {
        assertSecondLineIsRejected("S2,CS101,2026-12-04T08:30,extra");
    }

    @Test
    void loadRejectsInvalidTime() throws IOException {
        assertSecondLineIsRejected("S2,CS101,yesterday");
    }

    @Test
    void loadRejectsBlankStudentId() throws IOException {
        assertSecondLineIsRejected(",CS101,2026-12-04T08:30");
    }

    @Test
    void loadRejectsBlankCourseId() throws IOException {
        assertSecondLineIsRejected("S2,,2026-12-04T08:30");
    }

    @Test
    void loadRejectsDuplicateEnrollment() throws IOException {
        // same student and course as the first line, only the time differs
        assertSecondLineIsRejected("S1,CS101,2026-12-05T09:00");
    }
}
