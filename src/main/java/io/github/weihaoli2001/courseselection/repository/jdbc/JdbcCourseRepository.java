package io.github.weihaoli2001.courseselection.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.weihaoli2001.courseselection.model.Course;
import io.github.weihaoli2001.courseselection.model.TimeSlot;
import io.github.weihaoli2001.courseselection.repository.CourseRepository;

public class JdbcCourseRepository implements CourseRepository {
    private final Connection connection;

    public JdbcCourseRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Course course) {
        String insertCourseSql = """
                INSERT INTO course(id, name, credits, capacity, teacher_name)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY
                UPDATE name = ?, credits = ?, capacity = ?, teacher_name = ?;
                """;
        String deleteTimeSlotsSql = "DELETE FROM course_timeslot WHERE course_id = ?;";
        String insertTimeSlotsSql = "INSERT INTO course_timeslot(course_id, day_of_week, start_time, end_time) VALUES (?, ?, ?, ?);";
        try (
                PreparedStatement stmtInsertCourse = connection.prepareStatement(insertCourseSql);
                PreparedStatement stmtDeleteTimeSlots = connection.prepareStatement(deleteTimeSlotsSql);
                PreparedStatement stmtInsertTimeSlots = connection.prepareStatement(insertTimeSlotsSql);) {
            // Insert course
            stmtInsertCourse.setString(1, course.getId());
            stmtInsertCourse.setString(2, course.getName());
            stmtInsertCourse.setInt(3, course.getCredits());
            stmtInsertCourse.setInt(4, course.getCapacity());
            stmtInsertCourse.setString(5, course.getTeacherName());
            stmtInsertCourse.setString(6, course.getName());
            stmtInsertCourse.setInt(7, course.getCredits());
            stmtInsertCourse.setInt(8, course.getCapacity());
            stmtInsertCourse.setString(9, course.getTeacherName());
            stmtInsertCourse.executeUpdate();

            // Delete time slots
            stmtDeleteTimeSlots.setString(1, course.getId());
            stmtDeleteTimeSlots.executeUpdate();

            // Insert time slots
            for (TimeSlot timeSlot : course.getTimeSlots()) {
                stmtInsertTimeSlots.setString(1, course.getId());
                stmtInsertTimeSlots.setString(2, timeSlot.day().name());
                stmtInsertTimeSlots.setTime(3, Time.valueOf(timeSlot.start()));
                stmtInsertTimeSlots.setTime(4, Time.valueOf(timeSlot.end()));
                stmtInsertTimeSlots.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save course", e);
        }
    }

    @Override
    public List<Course> findAll() {
        String sql = """
                SELECT id, name, credits, capacity, teacher_name, day_of_week, start_time, end_time
                FROM course
                JOIN course_timeslot
                ON id=course_id;
                """;
        Map<String, Course> courses = new HashMap<>();
        try (
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();) {
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                int credits = rs.getInt("credits");
                int capacity = rs.getInt("capacity");
                String teacherName = rs.getString("teacher_name");
                DayOfWeek dayOfWeek = DayOfWeek.valueOf(rs.getString("day_of_week"));
                LocalTime startTime = rs.getTime("start_time").toLocalTime();
                LocalTime endTime = rs.getTime("end_time").toLocalTime();

                TimeSlot timeSlot = new TimeSlot(dayOfWeek, startTime, endTime);
                List<TimeSlot> timeSlots;

                if (courses.containsKey(id)) {
                    timeSlots = new ArrayList<>(courses.get(id).getTimeSlots());
                } else {
                    timeSlots = new ArrayList<>();
                }
                timeSlots.add(timeSlot);
                Course course = new Course(id, name, credits, capacity, teacherName, timeSlots);
                courses.put(id, course);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find all courses", e);
        }
        return List.copyOf(courses.values());
    }

    @Override
    public Optional<Course> findById(String courseId) {
        String sql = "SELECT id, name, credits, capacity, teacher_name, day_of_week, start_time, end_time FROM course JOIN course_timeslot ON id=course_id WHERE id = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                List<TimeSlot> timeSlots = new ArrayList<>();
                String id = rs.getString("id");
                String name = rs.getString("name");
                int credits = rs.getInt("credits");
                int capacity = rs.getInt("capacity");
                String teacherName = rs.getString("teacher_name");
                do {
                    timeSlots.add(new TimeSlot(DayOfWeek.valueOf(rs.getString("day_of_week")),
                            rs.getTime("start_time").toLocalTime(),
                            rs.getTime("end_time").toLocalTime()));
                } while (rs.next());
                return Optional.of(new Course(id, name, credits, capacity, teacherName, timeSlots));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find course by id", e);
        }
    }

    @Override
    public boolean deleteById(String courseId) {
        String deleteTimeSlotsSql = "DELETE FROM course_timeslot WHERE course_id = ?;";
        String deleteCourseSql = "DELETE FROM course WHERE id = ?;";
        try (
                PreparedStatement stmtDeleteTimeSlots = connection.prepareStatement(deleteTimeSlotsSql);
                PreparedStatement stmtDeleteCourse = connection.prepareStatement(deleteCourseSql)) {
            stmtDeleteTimeSlots.setString(1, courseId);
            stmtDeleteCourse.setString(1, courseId);
            stmtDeleteTimeSlots.executeUpdate();
            return stmtDeleteCourse.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete course by id", e);
        }
    }
}
