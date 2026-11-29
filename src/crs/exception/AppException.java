package crs.exception;

/** Base class of every checked exception thrown by the application. */
public class AppException extends Exception {
    public AppException(String message) { super(message); }
    public AppException(String message, Throwable cause) { super(message, cause); }
}
