package io.github.weihaoli2001.courseselection.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.weihaoli2001.courseselection.model.Student;

class JdbcStudentRepositoryTest {
    private Connection connection;
    private JdbcStudentRepository repo;
    private final String id = "test-" + UUID.randomUUID().toString().substring(0, 15);

    @BeforeEach
    void setUp() throws SQLException {
        Dotenv config = Dotenv.configure().ignoreIfMissing().load();
        String url = config.get("DB_URL");
        assumeTrue("jdbc:mysql://localhost:3306/course_selection".equals(url),
                "These tests require the local course_selection database");
        ConnectionFactory factory = new ConnectionFactory(
                url, config.get("DB_USERNAME"), config.get("DB_PASSWORD"));
        connection = factory.getConnection();
        connection.setAutoCommit(false);
        repo = new JdbcStudentRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            try (Connection current = connection) {
                current.rollback();
            }
        }
    }

    @Test
    void saveNewStudentMakesItVisibleInFindAll() {
        repo.save(new Student(id, "Alice"));
        assertSingleStudentWithName("Alice");
    }

    @Test
    void saveExistingIdUpdatesNameWithoutAddingAnotherRow() {
        repo.save(new Student(id, "Alice"));
        repo.save(new Student(id, "Bob"));
        assertSingleStudentWithName("Bob");
    }

    private void assertSingleStudentWithName(String expectedName) {
        int matches = 0;
        for (Student student : repo.findAll()) {
            if (id.equals(student.getId())) {
                matches++;
                assertEquals(expectedName, student.getName());
            }
        }
        assertEquals(1, matches);
    }

    @Test
    void findByIdReturnsExistingStudent() {
        repo.save(new Student(id, "Alice"));
        Student result = repo.findById(id).orElseThrow();
        assertEquals(id, result.getId());
        assertEquals("Alice", result.getName());
    }

    @Test
    void findByIdReturnsEmptyForMissingStudent() {
        assertTrue(repo.findById(id).isEmpty());
    }
}
