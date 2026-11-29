package crs.utility;

import crs.exception.ValidationException;
import java.util.regex.Pattern;

/** Central place for all input validation. Every method returns the cleaned value. */
public final class Validator {
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,59}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern COURSE_ID = Pattern.compile("^[A-Z]{2,4}\\d{3}$");

    private Validator() { }

    /** Rejects null/blank text and the '|' character (used as the file delimiter). */
    public static String requireText(String field, String value) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty.");
        }
        String v = value.trim();
        if (v.indexOf('|') >= 0) {
            throw new ValidationException(field + " cannot contain the '|' character.");
        }
        return v;
    }

    public static String personName(String field, String value) throws ValidationException {
        String v = requireText(field, value);
        if (!NAME.matcher(v).matches()) {
            throw new ValidationException(field + " must be 2-60 characters (letters, spaces, . ' - only).");
        }
        return v;
    }

    public static String email(String value) throws ValidationException {
        String v = requireText("Email", value);
        if (!EMAIL.matcher(v).matches()) {
            throw new ValidationException("Please enter a valid email address (e.g. name@college.edu).");
        }
        return v.toLowerCase();
    }

    public static String phone(String value) throws ValidationException {
        String v = requireText("Phone", value);
        if (!PHONE.matcher(v).matches()) {
            throw new ValidationException("Phone must be a 10-digit mobile number starting with 6-9.");
        }
        return v;
    }

    public static String password(String value) throws ValidationException {
        String v = requireText("Password", value);
        if (v.length() < 4) {
            throw new ValidationException("Password must be at least 4 characters long.");
        }
        return v;
    }

    public static String courseId(String value) throws ValidationException {
        String v = requireText("Course ID", value).toUpperCase();
        if (!COURSE_ID.matcher(v).matches()) {
            throw new ValidationException("Course ID must be 2-4 letters followed by 3 digits (e.g. CS101).");
        }
        return v;
    }

    public static String courseName(String value) throws ValidationException {
        String v = requireText("Course name", value);
        if (v.length() < 3 || v.length() > 60) {
            throw new ValidationException("Course name must be 3-60 characters long.");
        }
        return v;
    }

    /** Parses an integer typed by the user and checks it lies in [min, max]. */
    public static int integer(String field, String value, int min, int max) throws ValidationException {
        String v = requireText(field, value);
        int n;
        try {
            n = Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
        if (n < min || n > max) {
            throw new ValidationException(field + " must be between " + min + " and " + max + ".");
        }
        return n;
    }
}
