package crs.exception;

/** Thrown when user input is empty, malformed or out of range. */
public class ValidationException extends AppException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
