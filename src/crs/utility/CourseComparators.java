package crs.utility;

import crs.model.Course;
import java.util.Comparator;

/** COMPARATOR demo: reusable sorting strategies for the course catalogue. */
public final class CourseComparators {
    private CourseComparators() { }

    public static final Comparator<Course> BY_ID = Comparator.comparing(Course::getId);

    public static final Comparator<Course> BY_NAME =
            Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<Course> BY_CREDITS_DESC =
            Comparator.comparingInt(Course::getCredits).reversed().thenComparing(Course::getId);

    public static final Comparator<Course> BY_SEATS_DESC =
            Comparator.comparingInt(Course::getAvailableSeats).reversed().thenComparing(Course::getId);

    public static final Comparator<Course> BY_INSTRUCTOR =
            Comparator.comparing(Course::getInstructor, String.CASE_INSENSITIVE_ORDER).thenComparing(Course::getId);
}
