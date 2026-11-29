package crs.controller;

import crs.exception.AppException;
import crs.exception.AuthenticationException;
import crs.exception.PersistenceException;
import crs.model.Course;
import crs.model.Person;
import crs.model.RegistrationRecord;
import crs.model.Student;
import crs.repository.CourseRepository;
import crs.repository.FileDataStore;
import crs.repository.RegistrationRepository;
import crs.repository.StudentRepository;
import crs.service.AuthService;
import crs.service.CourseService;
import crs.service.RegistrationService;
import crs.service.ReportService;
import crs.service.StudentService;
import crs.utility.CourseComparators;
import crs.utility.SampleData;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * The single entry point used by the GUI (MVC "controller").
 * It wires repositories -> services together and saves the data files after every change,
 * so the UI never talks to repositories directly.
 */
public class AppController {
    private final StudentRepository studentRepo = new StudentRepository();
    private final CourseRepository courseRepo = new CourseRepository();
    private final RegistrationRepository regRepo = new RegistrationRepository();
    private final FileDataStore store;

    private final RegistrationService registrationService;
    private final StudentService studentService;
    private final CourseService courseService;
    private final ReportService reportService;
    private final AuthService authService;

    /**
     * @param dataDir          folder that holds the data files
     * @param seedSampleData   when no data files exist yet, create the sample students/courses
     */
    public AppController(Path dataDir, boolean seedSampleData) throws AppException {
        store = new FileDataStore(dataDir);
        registrationService = new RegistrationService(studentRepo, courseRepo, regRepo);
        studentService = new StudentService(studentRepo, registrationService);
        courseService = new CourseService(courseRepo, registrationService);
        reportService = new ReportService(studentRepo, courseRepo, registrationService, courseService);
        authService = new AuthService(studentRepo);

        if (store.hasData()) {
            store.load(studentRepo, courseRepo, regRepo);
            registrationService.rebuildEnrollmentCounts();
        } else if (seedSampleData) {
            SampleData.load(studentService, courseService, registrationService);
            persist();
        }
    }

    private void persist() throws PersistenceException {
        store.save(studentRepo, courseRepo, regRepo);
    }

    public List<String> getLoadWarnings() { return store.getWarnings(); }

    // ---------------------------------------------------------------- login
    public Person login(boolean admin, String idOrUser, String password) throws AuthenticationException {
        return admin ? authService.loginAdmin(idOrUser, password) : authService.loginStudent(idOrUser, password);
    }

    // ------------------------------------------------------------- students
    public List<Student> getStudents() { return studentService.getAll(); }

    public Student getStudent(int id) throws AppException { return studentService.getById(id); }

    public Student findStudent(String idText) throws AppException { return studentService.findByIdText(idText); }

    public Student addStudent(String name, String email, String dept, String sem, String phone, String pw)
            throws AppException {
        Student s = studentService.addStudent(name, email, dept, sem, phone, pw);
        persist();
        return s;
    }

    public void updateStudent(int id, String name, String email, String dept, String sem, String phone, String pw)
            throws AppException {
        studentService.updateStudent(id, name, email, dept, sem, phone, pw);
        persist();
    }

    public void deleteStudent(int id) throws AppException {
        studentService.deleteStudent(id);
        persist();
    }

    // -------------------------------------------------------------- courses
    public List<Course> getCourses() { return courseService.getAll(); }

    public List<Course> getCourses(Comparator<Course> order) { return courseService.getAll(order); }

    public List<Course> getAvailableCourses() { return courseService.getAvailable(CourseComparators.BY_ID); }

    public Course findCourse(String id) throws AppException { return courseService.getById(id); }

    public Course addCourse(String id, String name, String instructor, String credits, String capacity)
            throws AppException {
        Course c = courseService.addCourse(id, name, instructor, credits, capacity);
        persist();
        return c;
    }

    public void updateCourse(String id, String name, String instructor, String credits, String capacity)
            throws AppException {
        courseService.updateCourse(id, name, instructor, credits, capacity);
        persist();
    }

    public void deleteCourse(String id) throws AppException {
        courseService.deleteCourse(id);
        persist();
    }

    // ---------------------------------------------------------- registration
    public RegistrationRecord register(int studentId, String courseId) throws AppException {
        String cid = courseService.getById(courseId).getId();   // validates format + existence
        RegistrationRecord r = registrationService.register(studentId, cid);
        persist();
        return r;
    }

    public RegistrationRecord drop(int studentId, String courseId) throws AppException {
        String cid = courseService.getById(courseId).getId();
        RegistrationRecord r = registrationService.drop(studentId, cid);
        persist();
        return r;
    }

    public boolean isRegistered(int studentId, String courseId) {
        return registrationService.isRegistered(studentId, courseId);
    }

    public List<Course> getRegisteredCourses(int studentId) { return registrationService.getCoursesOf(studentId); }

    public int getTotalCredits(int studentId) { return registrationService.getTotalCredits(studentId); }

    public List<RegistrationRecord> getHistory(int studentId) { return registrationService.getHistory(studentId); }

    public List<RegistrationRecord> getRecentHistory(int limit) { return registrationService.getRecentHistory(limit); }

    // --------------------------------------------------------------- reports
    public ReportService reports() { return reportService; }

    public void exportReport(Path file) throws PersistenceException {
        try {
            Files.write(file, reportService.buildTextReport().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new PersistenceException("Could not write the report: " + e.getMessage(), e);
        }
    }
}
