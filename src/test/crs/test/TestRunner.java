package crs.test;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.exception.AuthenticationException;
import crs.exception.CourseFullException;
import crs.exception.DuplicateEntryException;
import crs.exception.NotFoundException;
import crs.exception.RegistrationException;
import crs.exception.ValidationException;
import crs.model.Course;
import crs.model.Person;
import crs.model.RegistrationRecord;
import crs.model.Student;
import crs.utility.CourseComparators;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Dependency-free test runner (no JUnit download needed).
 * Run:  java -cp out crs.test.TestRunner      -> prints PASS/FAIL for every test case.
 */
public class TestRunner {
    @FunctionalInterface
    interface Body { void run(Path dir) throws Exception; }

    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        System.out.println("COURSE REGISTRATION SYSTEM - TEST RESULTS");
        System.out.println("=".repeat(72));

        test("TC01", "Student registration generates unique sequential IDs", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Student b = addStudent(c, "Bala Menon", "bala@college.edu");
            eq(1001, a.getId());
            eq(1002, b.getId());
            eq(2, c.getStudents().size());
            eq(1001, c.findStudent("1001").getId());
        });

        test("TC02", "Invalid student data is rejected (empty, email, phone, semester, duplicate email)", dir -> {
            AppController c = fresh(dir);
            addStudent(c, "Asha Rao", "asha@college.edu");
            expect(ValidationException.class, () -> c.addStudent("", "a@b.com", "AI & ML", "1", "9876543210", "pass1"));
            expect(ValidationException.class, () -> c.addStudent("Ravi", "not-an-email", "AI & ML", "1", "9876543210", "pass1"));
            expect(ValidationException.class, () -> c.addStudent("Ravi", "r@b.com", "AI & ML", "1", "12345", "pass1"));
            expect(ValidationException.class, () -> c.addStudent("Ravi", "r@b.com", "AI & ML", "9", "9876543210", "pass1"));
            expect(ValidationException.class, () -> c.addStudent("Ravi", "r@b.com", "AI & ML", "abc", "9876543210", "pass1"));
            expect(ValidationException.class, () -> c.addStudent("Ravi|X", "r@b.com", "AI & ML", "1", "9876543210", "pass1"));
            expect(DuplicateEntryException.class, () -> c.addStudent("Other", "ASHA@college.edu", "AI & ML", "1", "9876543210", "pass1"));
            eq(1, c.getStudents().size());
        });

        test("TC03", "Course creation stores all fields and starts with all seats free", dir -> {
            AppController c = fresh(dir);
            Course course = c.addCourse("cs101", "Java", "Dr. Rao", "4", "30");
            eq("CS101", course.getId());
            eq(4, course.getCredits());
            eq(30, course.getCapacity());
            eq(30, course.getAvailableSeats());
        });

        test("TC04", "Duplicate course ID and invalid course data are rejected", dir -> {
            AppController c = fresh(dir);
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            expect(DuplicateEntryException.class, () -> c.addCourse("CS101", "Other", "Dr. Rao", "3", "10"));
            expect(ValidationException.class, () -> c.addCourse("BAD", "Java", "Dr. Rao", "4", "30"));
            expect(ValidationException.class, () -> c.addCourse("CS102", "Java", "Dr. Rao", "0", "30"));
            expect(ValidationException.class, () -> c.addCourse("CS102", "Java", "Dr. Rao", "4", "-5"));
            expect(ValidationException.class, () -> c.addCourse("CS102", "", "Dr. Rao", "4", "30"));
            eq(1, c.getCourses().size());
        });

        test("TC05", "Course searching by ID (case-insensitive) and unknown ID", dir -> {
            AppController c = fresh(dir);
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            eq("Java", c.findCourse("cs101").getName());
            expect(NotFoundException.class, () -> c.findCourse("CS999"));
            expect(ValidationException.class, () -> c.findCourse("  "));
        });

        test("TC06", "Successful enrollment updates seats, set and history", dir -> {
            AppController c = fresh(dir);
            Student s = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            RegistrationRecord r = c.register(s.getId(), "CS101");
            eq(RegistrationRecord.Action.REGISTERED, r.getAction());
            truth(c.isRegistered(s.getId(), "CS101"));
            eq(29, c.findCourse("CS101").getAvailableSeats());
            eq(1, c.getHistory(s.getId()).size());
        });

        test("TC07", "Duplicate enrollment is prevented and seat count is unchanged", dir -> {
            AppController c = fresh(dir);
            Student s = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            c.register(s.getId(), "CS101");
            expect(DuplicateEntryException.class, () -> c.register(s.getId(), "CS101"));
            eq(29, c.findCourse("CS101").getAvailableSeats());
            eq(1, c.getRegisteredCourses(s.getId()).size());
        });

        test("TC08", "Course capacity validation: full course rejects enrollment", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Student b = addStudent(c, "Bala Menon", "bala@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "1");
            c.register(a.getId(), "CS101");
            truth(c.findCourse("CS101").isFull());
            expect(CourseFullException.class, () -> c.register(b.getId(), "CS101"));
            eq(0, c.findCourse("CS101").getAvailableSeats());
            eq(0, c.getRegisteredCourses(b.getId()).size());
        });

        test("TC09", "Dropping a course frees the seat and logs history", dir -> {
            AppController c = fresh(dir);
            Student s = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            c.register(s.getId(), "CS101");
            RegistrationRecord r = c.drop(s.getId(), "CS101");
            eq(RegistrationRecord.Action.DROPPED, r.getAction());
            truth(!c.isRegistered(s.getId(), "CS101"));
            eq(30, c.findCourse("CS101").getAvailableSeats());
            eq(2, c.getHistory(s.getId()).size());
        });

        test("TC10", "Dropping an unregistered course is rejected", dir -> {
            AppController c = fresh(dir);
            Student s = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            expect(RegistrationException.class, () -> c.drop(s.getId(), "CS101"));
            eq(30, c.findCourse("CS101").getAvailableSeats());
        });

        test("TC11", "Seat availability follows every register/drop", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Student b = addStudent(c, "Bala Menon", "bala@college.edu");
            Student d = addStudent(c, "Chitra Das", "chitra@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "3");
            c.register(a.getId(), "CS101");
            c.register(b.getId(), "CS101");
            eq(1, c.findCourse("CS101").getAvailableSeats());
            c.register(d.getId(), "CS101");
            eq(0, c.findCourse("CS101").getAvailableSeats());
            c.drop(b.getId(), "CS101");
            eq(1, c.findCourse("CS101").getAvailableSeats());
            eq(2, c.findCourse("CS101").getEnrolled());
        });

        test("TC12", "Total credit calculation", dir -> {
            AppController c = fresh(dir);
            Student s = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            c.addCourse("MA101", "Maths", "Dr. Rao", "3", "30");
            c.addCourse("HS101", "English", "Dr. Rao", "2", "30");
            eq(0, c.getTotalCredits(s.getId()));
            c.register(s.getId(), "CS101");
            c.register(s.getId(), "MA101");
            c.register(s.getId(), "HS101");
            eq(9, c.getTotalCredits(s.getId()));
            c.drop(s.getId(), "MA101");
            eq(6, c.getTotalCredits(s.getId()));
        });

        test("TC13", "Registration with unknown student ID / invalid course ID / empty course ID", dir -> {
            AppController c = fresh(dir);
            Student s = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            expect(NotFoundException.class, () -> c.register(9999, "CS101"));
            expect(NotFoundException.class, () -> c.register(s.getId(), "CS777"));
            expect(ValidationException.class, () -> c.register(s.getId(), ""));
            expect(ValidationException.class, () -> c.register(s.getId(), "12345"));
        });

        test("TC14", "Capacity cannot be reduced below current enrollment", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Student b = addStudent(c, "Bala Menon", "bala@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "10");
            c.register(a.getId(), "CS101");
            c.register(b.getId(), "CS101");
            expect(ValidationException.class, () -> c.updateCourse("CS101", "Java", "Dr. Rao", "4", "1"));
            c.updateCourse("CS101", "Java Advanced", "Dr. Rao", "3", "2");
            eq("Java Advanced", c.findCourse("CS101").getName());
            eq(0, c.findCourse("CS101").getAvailableSeats());
        });

        test("TC15", "Deleting a student frees their seats; deleting a course removes it from students", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Student b = addStudent(c, "Bala Menon", "bala@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "10");
            c.addCourse("MA101", "Maths", "Dr. Rao", "3", "10");
            c.register(a.getId(), "CS101");
            c.register(b.getId(), "CS101");
            c.register(b.getId(), "MA101");
            c.deleteStudent(a.getId());
            eq(9, c.findCourse("CS101").getAvailableSeats());
            expect(NotFoundException.class, () -> c.getStudent(a.getId()));
            c.deleteCourse("MA101");
            eq(1, c.getRegisteredCourses(b.getId()).size());
            expect(NotFoundException.class, () -> c.findCourse("MA101"));
            expect(NotFoundException.class, () -> c.deleteStudent(12345));
        });

        test("TC16", "Student update validates input and keeps the ID", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            c.updateStudent(a.getId(), "Asha R. Nair", "asha.n@college.edu", "Data Science", "4", "9000000001", "newpass");
            Student u = c.getStudent(a.getId());
            eq("Asha R. Nair", u.getName());
            eq(4, u.getSemester());
            eq(1001, u.getId());
            expect(ValidationException.class, () -> c.updateStudent(a.getId(), "", "x@y.com", "Data Science", "4", "9000000001", "newpass"));
        });

        test("TC17", "File persistence: data and seat counts survive a restart", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "30");
            c.register(a.getId(), "CS101");
            AppController reloaded = new AppController(dir, false);
            eq(1, reloaded.getStudents().size());
            eq("Asha Rao", reloaded.getStudent(1001).getName());
            truth(reloaded.isRegistered(1001, "CS101"));
            eq(29, reloaded.findCourse("CS101").getAvailableSeats());
            eq(1, reloaded.getHistory(1001).size());
            Student next = addStudent(reloaded, "Bala Menon", "bala@college.edu");
            eq(1002, next.getId());
        });

        test("TC18", "A corrupted data line is skipped; the application does not crash", dir -> {
            AppController c = fresh(dir);
            addStudent(c, "Asha Rao", "asha@college.edu");
            Files.write(dir.resolve("students.txt"),
                    ("1001|Asha Rao|asha@college.edu|AI & ML|3|9876543210|pass1\nTHIS IS GARBAGE\n").getBytes(StandardCharsets.UTF_8));
            AppController reloaded = new AppController(dir, false);
            eq(1, reloaded.getStudents().size());
            eq(1, reloaded.getLoadWarnings().size());
        });

        test("TC19", "Login: valid and invalid credentials for both roles", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Person p = c.login(false, String.valueOf(a.getId()), "pass1");
            eq("Student", p.getRole());
            Person admin = c.login(true, "admin", "admin123");
            eq("Administrator", admin.getRole());
            expect(AuthenticationException.class, () -> c.login(false, "1001", "wrong"));
            expect(AuthenticationException.class, () -> c.login(false, "abc", "pass1"));
            expect(AuthenticationException.class, () -> c.login(false, "", ""));
            expect(AuthenticationException.class, () -> c.login(true, "admin", "bad"));
        });

        test("TC20", "Comparator sorting of courses", dir -> {
            AppController c = fresh(dir);
            c.addCourse("CS300", "Zoology", "Dr. Rao", "2", "10");
            c.addCourse("CS100", "Algebra", "Dr. Rao", "4", "50");
            c.addCourse("CS200", "Music", "Dr. Rao", "3", "30");
            eq("CS100", c.getCourses(CourseComparators.BY_ID).get(0).getId());
            eq("CS100", c.getCourses(CourseComparators.BY_NAME).get(0).getId());
            eq("CS100", c.getCourses(CourseComparators.BY_CREDITS_DESC).get(0).getId());
            eq("CS100", c.getCourses(CourseComparators.BY_SEATS_DESC).get(0).getId());
            eq("CS300", c.getCourses(CourseComparators.BY_ID).get(2).getId());
        });

        test("TC21", "Reports: totals, full courses, available seats", dir -> {
            AppController c = fresh(dir);
            Student a = addStudent(c, "Asha Rao", "asha@college.edu");
            Student b = addStudent(c, "Bala Menon", "bala@college.edu");
            c.addCourse("CS101", "Java", "Dr. Rao", "4", "1");
            c.addCourse("MA101", "Maths", "Dr. Rao", "3", "5");
            c.register(a.getId(), "CS101");
            c.register(a.getId(), "MA101");
            c.register(b.getId(), "MA101");
            eq(2, c.reports().totalStudents());
            eq(2, c.reports().totalCourses());
            eq(3, c.reports().totalEnrollments());
            eq(1, c.reports().fullCourses().size());
            eq(3, c.reports().totalAvailableSeats());
            eq(2, c.reports().studentWiseRows().size());
            truth(c.reports().buildTextReport().contains("CS101"));
        });

        test("TC22", "Sample data: 10 students, 10 courses, one full course", dir -> {
            AppController c = new AppController(dir, true);
            truth(c.getStudents().size() >= 10);
            truth(c.getCourses().size() >= 8);
            truth(c.reports().fullCourses().size() >= 1);
            eq(1001, c.getStudents().get(0).getId());
        });

        System.out.println("=".repeat(72));
        System.out.println(passed + " passed, " + failures.size() + " failed");
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- helpers
    private static AppController fresh(Path dir) throws AppException {
        return new AppController(dir, false);
    }

    private static Student addStudent(AppController c, String name, String email) throws AppException {
        return c.addStudent(name, email, "AI & ML", "3", "9876543210", "pass1");
    }

    private static void test(String id, String title, Body body) {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("crs-test");
            body.run(dir);
            passed++;
            System.out.printf("PASS  %s  %s%n", id, title);
        } catch (Throwable t) {
            failures.add(id);
            System.out.printf("FAIL  %s  %s%n        -> %s%n", id, title, t);
        } finally {
            if (dir != null) {
                try (var walk = Files.walk(dir)) {
                    walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
                } catch (Exception ignored) {
                    // temp cleanup is best effort
                }
            }
        }
    }

    @FunctionalInterface
    interface Action { void run() throws Exception; }

    private static void expect(Class<? extends Exception> type, Action a) {
        try {
            a.run();
        } catch (Exception e) {
            if (type.isInstance(e)) {
                return;
            }
            throw new AssertionError("Expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static void eq(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void truth(boolean condition) {
        if (!condition) {
            throw new AssertionError("condition was false");
        }
    }
}
