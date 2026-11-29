package crs.model;

import crs.exception.CourseFullException;
import crs.exception.RegistrationException;
import crs.exception.ValidationException;

/**
 * A course offered by the college. The course itself guards its own seat
 * counter (ENCAPSULATION): enroll() and drop() are the only ways to change it.
 */
public class Course {
    private final String id;
    private String name;
    private String instructor;
    private int credits;
    private int capacity;
    private int enrolled;

    public Course(String id, String name, String instructor, int credits, int capacity) {
        this.id = id;
        this.name = name;
        this.instructor = instructor;
        this.credits = credits;
        this.capacity = capacity;
        this.enrolled = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getInstructor() { return instructor; }
    public int getCredits() { return credits; }
    public int getCapacity() { return capacity; }
    public int getEnrolled() { return enrolled; }
    public int getAvailableSeats() { return capacity - enrolled; }
    public boolean isFull() { return enrolled >= capacity; }

    public double getOccupancyPercent() {
        return capacity == 0 ? 0 : (enrolled * 100.0) / capacity;
    }

    public void setName(String name) { this.name = name; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public void setCredits(int credits) { this.credits = credits; }

    /** Capacity may never drop below the number of students already enrolled. */
    public void setCapacity(int newCapacity) throws ValidationException {
        if (newCapacity < enrolled) {
            throw new ValidationException("Capacity cannot be less than the "
                    + enrolled + " student(s) already enrolled in " + id + ".");
        }
        this.capacity = newCapacity;
    }

    /** Takes one seat. */
    public void enroll() throws CourseFullException {
        if (isFull()) {
            throw new CourseFullException("Course " + id + " (" + name
                    + ") is full: " + enrolled + "/" + capacity + " seats taken.");
        }
        enrolled++;
    }

    /** Frees one seat. */
    public void drop() throws RegistrationException {
        if (enrolled <= 0) {
            throw new RegistrationException("Course " + id + " has no enrolled students to drop.");
        }
        enrolled--;
    }

    /** Used only when data is loaded from file, to rebuild the seat counter. */
    public void restoreEnrolledCount(int count) { this.enrolled = Math.max(0, count); }

    @Override
    public String toString() { return id + " - " + name; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Course && id.equals(((Course) o).id));
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}
