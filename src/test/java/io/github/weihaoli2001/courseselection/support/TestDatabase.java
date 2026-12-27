package io.github.weihaoli2001.courseselection.support;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.weihaoli2001.courseselection.repository.jdbc.ConnectionFactory;

public final class TestDatabase {
    private static final String TEST_URL = "jdbc:mysql://localhost:3306/course_selection_test";

    private TestDatabase() {
    }

    public static ConnectionFactory createConnectionFactory() {
        Dotenv config = Dotenv.configure().ignoreIfMissing().load();
        String url = config.get("TEST_DB_URL");
        String username = config.get("TEST_DB_USERNAME");
        String password = config.get("TEST_DB_PASSWORD");

        assumeTrue(TEST_URL.equals(url), "Set TEST_DB_URL to " + TEST_URL);
        assumeTrue("course_test".equals(username), "Set TEST_DB_USERNAME to course_test");
        assumeTrue(password != null && !password.isBlank(), "Set TEST_DB_PASSWORD");

        return new ConnectionFactory(url, username, password);
    }
}
