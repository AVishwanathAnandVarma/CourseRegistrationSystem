package crs.service;

import crs.model.Course;
import crs.model.Student;
import crs.repository.CourseRepository;
import crs.repository.StudentRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Builds the figures and table rows shown on the Reports page. */
public class ReportService {
    private final StudentRepository studentRepo;
    private final CourseRepository courseRepo;
    private final RegistrationService registrationService;
    private final CourseService courseService;

    public ReportService(StudentRepository studentRepo, CourseRepository courseRepo,
                         RegistrationService registrationService, CourseService courseService) {
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.registrationService = registrationService;
        this.courseService = courseService;
    }

    public int totalStudents() { return studentRepo.count(); }

    public int totalCourses() { return courseRepo.count(); }

    public int totalEnrollments() { return registrationService.totalEnrollments(); }

    public int totalAvailableSeats() {
        int seats = 0;
        for (Course c : courseRepo.findAll()) {
            seats += c.getAvailableSeats();
        }
        return seats;
    }

    public List<Course> fullCourses() {
        List<Course> result = new ArrayList<>();
        for (Course c : courseService.getAll()) {
            if (c.isFull()) {
                result.add(c);
            }
        }
        return result;
    }

    /** Row = [id, name, instructor, capacity, enrolled, available, occupancy%] */
    public List<Object[]> courseWiseRows() {
        List<Object[]> rows = new ArrayList<>();
        for (Course c : courseService.getAll()) {
            rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCapacity(),
                    c.getEnrolled(), c.getAvailableSeats(), (int) Math.round(c.getOccupancyPercent())});
        }
        return rows;
    }

    /** Row = [id, name, instructor, capacity, enrolled] */
    public List<Object[]> fullCourseRows() {
        List<Object[]> rows = new ArrayList<>();
        for (Course c : fullCourses()) {
            rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCapacity(), c.getEnrolled()});
        }
        return rows;
    }

    /** Row = [student id, name, department, number of courses, credits, course ids] */
    public List<Object[]> studentWiseRows() {
        List<Object[]> rows = new ArrayList<>();
        for (Student s : studentRepo.findAll()) {
            List<Course> courses = registrationService.getCoursesOf(s.getId());
            StringBuilder ids = new StringBuilder();
            for (Course c : courses) {
                if (ids.length() > 0) ids.append(", ");
                ids.append(c.getId());
            }
            rows.add(new Object[]{s.getId(), s.getName(), s.getDepartment(), courses.size(),
                    registrationService.getTotalCredits(s.getId()), ids.length() == 0 ? "-" : ids.toString()});
        }
        return rows;
    }

    /** Plain-text version of the whole report, used by the "Export" button. */
    public String buildTextReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("COURSE REGISTRATION SYSTEM - REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))).append("\n");
        sb.append("=".repeat(78)).append("\n\n");
        sb.append(String.format("Total registered students : %d%n", totalStudents()));
        sb.append(String.format("Total available courses   : %d%n", totalCourses()));
        sb.append(String.format("Total enrolments          : %d%n", totalEnrollments()));
        sb.append(String.format("Fully occupied courses    : %d%n", fullCourses().size()));
        sb.append(String.format("Total available seats     : %d%n%n", totalAvailableSeats()));

        sb.append("COURSE-WISE ENROLLMENT\n").append("-".repeat(78)).append("\n");
        sb.append(String.format("%-8s %-32s %8s %9s %9s%n", "ID", "Course", "Capacity", "Enrolled", "Available"));
        for (Object[] r : courseWiseRows()) {
            sb.append(String.format("%-8s %-32s %8d %9d %9d%n", r[0], r[1], r[3], r[4], r[5]));
        }

        sb.append("\nFULLY OCCUPIED COURSES\n").append("-".repeat(78)).append("\n");
        List<Object[]> full = fullCourseRows();
        if (full.isEmpty()) {
            sb.append("None\n");
        }
        for (Object[] r : full) {
            sb.append(String.format("%-8s %-32s %s%n", r[0], r[1], r[2]));
        }

        sb.append("\nSTUDENT-WISE REGISTRATIONS\n").append("-".repeat(78)).append("\n");
        sb.append(String.format("%-6s %-22s %7s %7s  %s%n", "ID", "Student", "Courses", "Credits", "Course IDs"));
        for (Object[] r : studentWiseRows()) {
            sb.append(String.format("%-6s %-22s %7d %7d  %s%n", r[0], r[1], r[3], r[4], r[5]));
        }
        return sb.toString();
    }
}
