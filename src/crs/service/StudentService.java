package crs.service;

import crs.exception.AppException;
import crs.exception.DuplicateEntryException;
import crs.exception.NotFoundException;
import crs.exception.ValidationException;
import crs.model.Student;
import crs.repository.StudentRepository;
import crs.utility.Validator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Business rules for student records. */
public class StudentService {
    public static final String[] DEPARTMENTS = {
            "Computer Science", "Information Technology", "AI & ML", "Data Science", "Electronics"
    };

    private final StudentRepository repo;
    private final RegistrationService registrationService;

    public StudentService(StudentRepository repo, RegistrationService registrationService) {
        this.repo = repo;
        this.registrationService = registrationService;
    }

    /** Validates the input, generates a unique ID and stores the student. */
    public Student addStudent(String name, String email, String department, String semester,
                              String phone, String password) throws AppException {
        String n = Validator.personName("Name", name);
        String e = Validator.email(email);
        String d = validateDepartment(department);
        int sem = Validator.integer("Semester", semester, 1, 8);
        String ph = Validator.phone(phone);
        String pw = Validator.password(password);
        if (repo.emailInUse(e, -1)) {
            throw new DuplicateEntryException("A student with email " + e + " already exists.");
        }
        Student s = new Student(repo.nextId(), n, e, d, sem, ph, pw);
        repo.add(s);
        return s;
    }

    public Student updateStudent(int id, String name, String email, String department, String semester,
                                 String phone, String password) throws AppException {
        Student s = getById(id);
        String n = Validator.personName("Name", name);
        String e = Validator.email(email);
        String d = validateDepartment(department);
        int sem = Validator.integer("Semester", semester, 1, 8);
        String ph = Validator.phone(phone);
        String pw = Validator.password(password);
        if (repo.emailInUse(e, id)) {
            throw new DuplicateEntryException("Another student already uses email " + e + ".");
        }
        s.setName(n);
        s.setEmail(e);
        s.setDepartment(d);
        s.setSemester(sem);
        s.setPhone(ph);
        s.setPassword(pw);
        return s;
    }

    public void deleteStudent(int id) throws NotFoundException {
        getById(id);
        registrationService.removeStudent(id);   // free seats first
        repo.remove(id);
    }

    public Student getById(int id) throws NotFoundException {
        Student s = repo.findById(id);
        if (s == null) {
            throw new NotFoundException("No student found with ID " + id + ".");
        }
        return s;
    }

    /** Accepts the ID as typed text (as it comes from a text field). */
    public Student findByIdText(String idText) throws AppException {
        int id = Validator.integer("Student ID", idText, 1, Integer.MAX_VALUE);
        return getById(id);
    }

    public List<Student> getAll() {
        List<Student> list = repo.findAll();
        list.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return list;
    }

    public List<Student> searchByName(String keyword) {
        List<Student> result = new ArrayList<>();
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        Iterator<Student> it = repo.findAll().iterator();
        while (it.hasNext()) {
            Student s = it.next();
            if (s.getName().toLowerCase().contains(k)) {
                result.add(s);
            }
        }
        return result;
    }

    private String validateDepartment(String department) throws ValidationException {
        String d = Validator.requireText("Department", department);
        for (String known : DEPARTMENTS) {
            if (known.equals(d)) {
                return d;
            }
        }
        throw new ValidationException("Please choose a department from the list.");
    }
}
