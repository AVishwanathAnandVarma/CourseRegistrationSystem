package crs.exception;

/** Thrown when a course has no seats left. */
public class CourseFullException extends AppException {
    public CourseFullException(String message) { super(message); }
    public CourseFullException(String message, Throwable cause) { super(message, cause); }
}
