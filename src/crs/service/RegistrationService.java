package crs.service;

import crs.exception.DuplicateEntryException;
import crs.exception.NotFoundException;
import crs.exception.RegistrationException;
import crs.exception.CourseFullException;
import crs.model.Course;
import crs.model.RegistrationRecord;
import crs.model.RegistrationRecord.Action;
import crs.model.Student;
import crs.repository.CourseRepository;
import crs.repository.RegistrationRepository;
import crs.repository.StudentRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.HashSet;

/** Business rules for registering and dropping courses. */
public class RegistrationService {
    private final StudentRepository studentRepo;
    private final CourseRepository courseRepo;
    private final RegistrationRepository regRepo;

    public RegistrationService(StudentRepository studentRepo, CourseRepository courseRepo,
                               RegistrationRepository regRepo) {
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.regRepo = regRepo;
    }

    /**
     * Registers a student for a course.
     * Checks, in order: student exists -> course exists -> not already registered -> seat available.
     */
    public RegistrationRecord register(int studentId, String courseId)
            throws NotFoundException, DuplicateEntryException, CourseFullException {
        Student student = studentRepo.findById(studentId);
        if (student == null) {
            throw new NotFoundException("No student found with ID " + studentId + ".");
        }
        Course course = courseRepo.findById(courseId);
        if (course == null) {
            throw new NotFoundException("Invalid course ID: " + courseId + ".");
        }
        if (regRepo.isRegistered(studentId, courseId)) {
            throw new DuplicateEntryException(student.getName() + " is already registered for "
                    + courseId + ".");
        }
        course.enroll();                       // throws CourseFullException when no seats are left
        regRepo.add(studentId, courseId);      // HashSet guarantees no duplicates
        RegistrationRecord record = new RegistrationRecord(studentId, courseId, Action.REGISTERED, LocalDateTime.now());
        regRepo.addHistory(record);
        return record;
    }

    /** Drops a registered course and gives the seat back. */
    public RegistrationRecord drop(int studentId, String courseId)
            throws NotFoundException, RegistrationException {
        if (!studentRepo.existsById(studentId)) {
            throw new NotFoundException("No student found with ID " + studentId + ".");
        }
        Course course = courseRepo.findById(courseId);
        if (course == null) {
            throw new NotFoundException("Invalid course ID: " + courseId + ".");
        }
        if (!regRepo.isRegistered(studentId, courseId)) {
            throw new RegistrationException("Student " + studentId + " is not registered for "
                    + courseId + ", so it cannot be dropped.");
        }
        regRepo.remove(studentId, courseId);
        course.drop();
        RegistrationRecord record = new RegistrationRecord(studentId, courseId, Action.DROPPED, LocalDateTime.now());
        regRepo.addHistory(record);
        return record;
    }

    public boolean isRegistered(int studentId, String courseId) {
        return regRepo.isRegistered(studentId, courseId);
    }

    /** Courses of a student, traversed with an Iterator over the HashSet of course IDs. */
    public List<Course> getCoursesOf(int studentId) {
        List<Course> result = new ArrayList<>();
        Iterator<String> it = regRepo.coursesOf(studentId).iterator();
        while (it.hasNext()) {
            Course c = courseRepo.findById(it.next());
            if (c != null) {
                result.add(c);
            }
        }
        result.sort(crs.utility.CourseComparators.BY_ID);
        return result;
    }

    public int getTotalCredits(int studentId) {
        int total = 0;
        for (Course c : getCoursesOf(studentId)) {
            total += c.getCredits();
        }
        return total;
    }

    public List<Student> getStudentsIn(String courseId) {
        List<Student> result = new ArrayList<>();
        for (int id : regRepo.studentsIn(courseId)) {
            Student s = studentRepo.findById(id);
            if (s != null) {
                result.add(s);
            }
        }
        return result;
    }

    public List<RegistrationRecord> getHistory(int studentId) {
        List<RegistrationRecord> list = regRepo.historyOf(studentId);
        java.util.Collections.reverse(list);   // newest first
        return list;
    }

    public List<RegistrationRecord> getRecentHistory(int limit) {
        List<RegistrationRecord> all = regRepo.allHistory();
        java.util.Collections.reverse(all);
        return all.size() > limit ? new ArrayList<>(all.subList(0, limit)) : all;
    }

    public int totalEnrollments() { return regRepo.totalEnrollments(); }

    /** Called when a student is deleted: frees all their seats and removes their records. */
    public void removeStudent(int studentId) {
        for (String courseId : new ArrayList<>(regRepo.coursesOf(studentId))) {
            Course c = courseRepo.findById(courseId);
            if (c != null) {
                try {
                    c.drop();
                } catch (RegistrationException ignored) {
                    // counter already zero - nothing to free
                }
            }
        }
        regRepo.removeStudent(studentId);
    }

    /** Called when a course is deleted: removes it from every student's registration set. */
    public void removeCourse(String courseId) {
        regRepo.removeCourse(courseId);
    }

    /** After loading from file, recompute each course's enrolled counter from the registration sets. */
    public void rebuildEnrollmentCounts() {
        for (Course c : courseRepo.findAll()) {
            c.restoreEnrolledCount(0);
        }
        for (Map.Entry<Integer, HashSet<String>> e : regRepo.snapshot().entrySet()) {
            for (String courseId : e.getValue()) {
                Course c = courseRepo.findById(courseId);
                if (c != null) {
                    c.restoreEnrolledCount(c.getEnrolled() + 1);
                }
            }
        }
    }
}
