package crs.service;

import crs.exception.AuthenticationException;
import crs.model.Admin;
import crs.model.Person;
import crs.model.Student;
import crs.repository.StudentRepository;

/** Handles login for both roles. Returns a Person - the UI uses polymorphism to treat both alike. */
public class AuthService {
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";

    private final StudentRepository studentRepo;

    public AuthService(StudentRepository studentRepo) { this.studentRepo = studentRepo; }

    public Person loginAdmin(String username, String password) throws AuthenticationException {
        if (ADMIN_USERNAME.equals(username == null ? "" : username.trim())
                && ADMIN_PASSWORD.equals(password == null ? "" : password)) {
            return new Admin(1, "System Administrator", "admin@college.edu", ADMIN_USERNAME);
        }
        throw new AuthenticationException("Invalid admin username or password.");
    }

    public Person loginStudent(String idText, String password) throws AuthenticationException {
        if (idText == null || idText.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Please enter both Student ID and password.");
        }
        int id;
        try {
            id = Integer.parseInt(idText.trim());
        } catch (NumberFormatException e) {
            throw new AuthenticationException("Student ID must be a number (e.g. 1001).");
        }
        Student s = studentRepo.findById(id);
        if (s == null || !s.getPassword().equals(password)) {
            throw new AuthenticationException("Invalid Student ID or password.");
        }
        return s;
    }
}
