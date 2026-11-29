package crs.exception;

/** Thrown when reading or writing the data files fails. */
public class PersistenceException extends AppException {
    public PersistenceException(String message) { super(message); }
    public PersistenceException(String message, Throwable cause) { super(message, cause); }
}
