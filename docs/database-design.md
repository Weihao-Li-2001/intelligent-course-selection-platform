# Database Design

## ER Diagram

```mermaid
erDiagram
    student ||--o{ enrollment : has
    course ||--o{ enrollment : has
    course ||--|{ course_timeslot : has

    student {
        varchar id PK
        varchar name
    }

    course {
        varchar id PK
        varchar name
        int credits
        int capacity
        varchar teacher_name
    }

    enrollment {
        varchar student_id PK, FK
        varchar course_id PK, FK
        datetime enrolled_at
    }

    course_timeslot {
        varchar course_id PK, FK
        varchar day_of_week PK
        time start_time PK
        time end_time
    }
```

## Design Decisions

### 1. Separate Course Time Slots

A course can have multiple time slots. Storing them in a separate
table avoids duplicating course information and makes it easier
to query and compare time slots.

### 2. Composite Primary Key for Enrollment

The composite primary key (student_id, course_id) prevents a
student from enrolling in the same course more than once.
Including enrolled_at in the primary key would allow duplicate
enrollments with different timestamps.

### 3. Time Slot Conflict Validation

The composite primary key (course_id, day_of_week, start_time)
prevents duplicate start times for the same course on the same
day. However, it cannot prevent overlapping time slots.
Therefore, the Course constructor checks for time conflicts
and ensures that each course has at least one time slot.