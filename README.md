# Intelligent Course Selection Platform

A course selection system in Java, built in stages: it starts as a layered command-line application and is planned to grow into a Spring Boot service that handles high-concurrency enrollment and recommends courses.

> **In development.** The CLI still saves enrollments to CSV. MySQL integration tests cover the JDBC repositories and enrollment transactions. Connecting the CLI to MySQL is the next step.

## Features

- Log in with a student ID (no password yet)
- Browse all courses with schedule, credits, capacity and remaining seats
- View your enrolled courses
- Enroll in and drop courses

An enrollment is rejected when:

- the student is already enrolled in the course
- the course is full
- the course overlaps with one the student already has
- the student's total would exceed 40 credits

Enrollments are saved to `data/enrollments.csv` after every change and loaded again at startup. Students and courses are fixed sample data for now.

If the file contains an invalid line, the program stops and reports the line number. Skipping the line would delete it the next time the file is saved.

## Getting Started

Requires JDK 21 and Maven.

```bash
git clone https://github.com/Weihao-Li-2001/intelligent-course-selection-platform.git
cd intelligent-course-selection-platform
mvn clean compile
java -cp target/classes io.github.weihaoli2001.courseselection.CourseSelectionApp
```

Run the test suite with Maven.

```bash
mvn clean test
```

### MySQL integration tests

The CLI runs without MySQL. To run the JDBC tests, create a separate local MySQL 8 database named `course_selection_test` and apply [schema.sql](src/main/resources/schema.sql) to the empty database. See the [database design](docs/database-design.md) for table relationships.

Set the three `TEST_DB_*` variables from [.env.example](.env.example) in the environment or a local `.env` file in the project root. Use `jdbc:mysql://localhost:3306/course_selection_test` and the local account `course_test` with SELECT, INSERT, UPDATE and DELETE privileges on the test database only. Keep credentials out of Git.

Run `mvn clean test` and check the skipped count. JDBC tests skip if the URL or username differs from the values above or the password is missing or blank. The empty-course test also skips if the course table already contains data.

Repository tests roll back their changes after each test. Service tests commit setup data, verify results on fresh connections and delete their own records by ID. One test uses Mockito to simulate a failure before commit and verify that the service rolls back before closing the connection.

## Try It

Log in as `S001`, `S002` or `S003`. The first run also creates sample enrollments that fill CS107. To start over, delete `data/enrollments.csv`.

```text
Student Id: S001
Welcome, Alice
1. View all courses
2. My courses
3. Enroll
4. Drop
0. Log out
Command: 3
Course id (0 to go back): CS101
Enrolled in CS101
Course id (0 to go back): CS102
Course CS102 conflicts with enrolled course CS101
Course id (0 to go back): CS107
Course is full: CS107
```

To reach the credit limit, enroll `S001` in CS101, CS103, CS104 and CS105 (40 credits), then try CS106.

## Architecture

```text
cli          console input and output
  |
service      enrollment rules and queries
  |
repository   storage interfaces with in-memory, CSV and JDBC implementations
```

- `model` holds the domain classes: `Course`, `Student`, `Enrollment` and `TimeSlot`.
- `exception` holds the business exceptions. Services throw them, and the CLI shows their messages.
- `CourseSelectionApp` creates the objects and connects the layers.

Design decisions:

- **Services depend on repository interfaces.** The CLI uses in-memory student and course repositories and a CSV enrollment repository. The JDBC repositories accept a shared connection so callers can manage transactions across multiple repositories.
- **Remaining seats are calculated, not stored.** Counting enrollments on each request costs more, but the number cannot drift from the actual enrollments.
- **The clock is injected.** Tests use a fixed time, so their results are repeatable.

Known limitation: enrollment checks the rules and then saves, without locking. This is safe for a single-user console, but concurrent requests could oversell a course. Reproducing and fixing that is part of the plan below.

## Roadmap

| Stage | Scope | Status |
|---|---|---|
| 1 | Command-line application | Working |
| 2 | CSV and MySQL persistence | JDBC repositories and enrollment transactions tested, CLI integration pending |
| 3 | REST API with Spring Boot, MyBatis and JWT authentication | Planned |
| 4 | High-concurrency enrollment: database locking compared with Redis, measured by load tests | Planned |
| 5 | Course recommendation service in Python | Planned |

## Tech Stack

Java 21, Maven, JUnit
