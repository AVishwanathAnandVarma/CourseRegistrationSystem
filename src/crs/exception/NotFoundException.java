package crs.exception;

/** Thrown when a student or course ID does not exist. */
public class NotFoundException extends AppException {
    public NotFoundException(String message) { super(message); }
    public NotFoundException(String message, Throwable cause) { super(message, cause); }
}
