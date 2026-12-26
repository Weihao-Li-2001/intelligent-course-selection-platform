package io.github.weihaoli2001.courseselection.repository.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.weihaoli2001.courseselection.model.Student;
import io.github.weihaoli2001.courseselection.repository.memory.InMemoryStudentRepository;

public class InMemoryStudentRepositoryTest {
    private InMemoryStudentRepository repo;

    private Student student(String id, String name) {
        return new Student(id, name);
    }

    @BeforeEach
    void setUp() {
        repo = new InMemoryStudentRepository();
    }

    @Test
    void saveWithExistingIdOverwritesStudent() {
        repo.save(student("S001", "Viktor"));
        repo.save(student("S001", "Judy"));
        Optional<Student> result = repo.findById("S001");
        assertTrue(result.isPresent());
        assertEquals("Judy", result.get().getName());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void findAllReturnsAllSavedStudents() {
        repo.save(student("S001", "Viktor"));
        repo.save(student("S002", "Judy"));
        assertEquals(List.of(student("S001", "Viktor"), student("S002", "Judy")), repo.findAll());
    }

    @Test
    void findAllReturnsEmptyListWhenRepoIsEmpty() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        repo.save(student("S001", "Viktor"));
        List<Student> students = repo.findAll();
        assertThrows(UnsupportedOperationException.class, () -> students.add(new Student("S002", "Judy")));
    }

    @Test
    void findByIdReturnsSavedStudent() {
        Student a = student("S001", "Viktor");
        Student b = student("S002", "Lily");
        repo.save(a);
        repo.save(b);
        Optional<Student> result = repo.findById("S002");
        assertTrue(result.isPresent());
        assertEquals("Lily", result.get().getName());
    }

    @Test
    void findByIdReturnsEmptyWhenNotExists() {
        Student a = student("S001", "Viktor");
        repo.save(a);
        assertTrue(repo.findById("S002").isEmpty());
    }
}
