CREATE TABLE student (
    id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);

CREATE TABLE course (
    id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    credits INT NOT NULL,
    capacity INT NOT NULL,
    teacher_name VARCHAR(50) NOT NULL
);

CREATE TABLE enrollment (
    student_id VARCHAR(20),
    course_id VARCHAR(20),
    enrolled_at DATETIME NOT NULL,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (course_id) REFERENCES course(id),
    FOREIGN KEY (student_id) REFERENCES student(id)
);

CREATE TABLE course_timeslot (
    course_id VARCHAR(20),
    day_of_week ENUM(
        'MONDAY',
        'TUESDAY',
        'WEDNESDAY',
        'THURSDAY',
        'FRIDAY',
        'SATURDAY',
        'SUNDAY'
    ) NOT NULL,
    start_time TIME,
    end_time TIME NOT NULL,
    PRIMARY KEY (course_id, day_of_week, start_time),
    FOREIGN KEY (course_id) REFERENCES course(id)
);