package crs.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One entry of a student's registration history (a register or a drop event). */
public class RegistrationRecord {
    public enum Action { REGISTERED, DROPPED }

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    private final int studentId;
    private final String courseId;
    private final Action action;
    private final LocalDateTime timestamp;

    public RegistrationRecord(int studentId, String courseId, Action action, LocalDateTime timestamp) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.action = action;
        this.timestamp = timestamp;
    }

    public int getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public Action getAction() { return action; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getFormattedTime() { return timestamp.format(FORMAT); }
    public String getShortTime() { return timestamp.format(SHORT); }
}
