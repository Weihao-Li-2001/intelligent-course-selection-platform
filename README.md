# Intelligent Course Selection Platform

A course selection system in Java, built in stages: it starts as a layered command-line application and is planned to grow into a Spring Boot service that handles high-concurrency enrollment and recommends courses.

> **Status: in development.** The in-memory command-line version works. Everything under [Roadmap](#roadmap) marked as planned is not implemented yet.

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

Data is kept in memory, so it resets every time the program starts.

## Getting Started

Requires JDK 21 and Maven.

```bash
git clone https://github.com/Weihao-Li-2001/intelligent-course-selection-platform.git
cd intelligent-course-selection-platform
mvn clean compile
java -cp target/classes io.github.weihaoli2001.courseselection.CourseSelectionApp
```

Run the tests:

```bash
mvn clean test
```

## Try It

Sample data is loaded at startup. Log in as `S001`, `S002` or `S003`.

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
repository   storage interfaces, with in-memory implementations
```

- `model` holds the domain classes: `Course`, `Student`, `Enrollment` and `TimeSlot`.
- `exception` holds the business exceptions. Services throw them, and the CLI shows their messages.
- `CourseSelectionApp` creates the objects and connects the layers.

Design decisions:

- **Services depend on repository interfaces.** Storage can move to MySQL without changing the enrollment rules.
- **Remaining seats are calculated, not stored.** Counting enrollments on each request costs more, but the number cannot drift from the actual enrollments.
- **The clock is injected.** Tests use a fixed time, so their results are repeatable.

Known limitation: enrollment checks the rules and then saves, without locking. This is safe for a single-user console, but concurrent requests could oversell a course. Reproducing and fixing that is part of the plan below.

## Roadmap

| Stage | Scope | Status |
|---|---|---|
| 1 | In-memory command-line application | Working |
| 2 | Persistence with MySQL and JDBC | Planned |
| 3 | REST API with Spring Boot, MyBatis and JWT authentication | Planned |
| 4 | High-concurrency enrollment: database locking compared with Redis, measured by load tests | Planned |
| 5 | Course recommendation service in Python | Planned |

## Tech Stack

Java 21, Maven, JUnit
