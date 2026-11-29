package crs.exception;

/** Thrown for invalid registration or drop operations. */
public class RegistrationException extends AppException {
    public RegistrationException(String message) { super(message); }
    public RegistrationException(String message, Throwable cause) { super(message, cause); }
}
