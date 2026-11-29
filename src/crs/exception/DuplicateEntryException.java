package crs.exception;

/** Thrown when a student/course/registration already exists. */
public class DuplicateEntryException extends AppException {
    public DuplicateEntryException(String message) { super(message); }
    public DuplicateEntryException(String message, Throwable cause) { super(message, cause); }
}
