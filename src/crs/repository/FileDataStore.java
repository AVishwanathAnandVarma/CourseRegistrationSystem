package crs.repository;

import crs.exception.PersistenceException;
import crs.model.Course;
import crs.model.RegistrationRecord;
import crs.model.Student;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * FILE HANDLING: saves/loads the three repositories as plain text files
 * (one record per line, fields separated by '|') inside the data folder.
 */
public class FileDataStore {
    private static final String STUDENTS = "students.txt";
    private static final String COURSES = "courses.txt";
    private static final String REGISTRATIONS = "registrations.txt";
    private static final String HISTORY = "history.txt";

    private final Path dir;
    private final List<String> warnings = new ArrayList<>();

    public FileDataStore(Path dir) { this.dir = dir; }

    public boolean hasData() {
        return Files.exists(dir.resolve(STUDENTS)) && Files.exists(dir.resolve(COURSES));
    }

    /** Lines that could not be read during the last load(). */
    public List<String> getWarnings() { return warnings; }

    // ------------------------------------------------------------------ save
    public void save(StudentRepository students, CourseRepository courses,
                     RegistrationRepository registrations) throws PersistenceException {
        try {
            Files.createDirectories(dir);

            List<String> lines = new ArrayList<>();
            for (Student s : students.findAll()) {
                lines.add(String.join("|", String.valueOf(s.getId()), s.getName(), s.getEmail(),
                        s.getDepartment(), String.valueOf(s.getSemester()), s.getPhone(), s.getPassword()));
            }
            write(STUDENTS, lines);

            lines = new ArrayList<>();
            for (Course c : courses.findAll()) {
                lines.add(String.join("|", c.getId(), c.getName(), c.getInstructor(),
                        String.valueOf(c.getCredits()), String.valueOf(c.getCapacity())));
            }
            write(COURSES, lines);

            lines = new ArrayList<>();
            for (Map.Entry<Integer, HashSet<String>> e : registrations.snapshot().entrySet()) {
                for (String courseId : e.getValue()) {
                    lines.add(e.getKey() + "|" + courseId);
                }
            }
            write(REGISTRATIONS, lines);

            lines = new ArrayList<>();
            for (RegistrationRecord r : registrations.allHistory()) {
                lines.add(String.join("|", String.valueOf(r.getStudentId()), r.getCourseId(),
                        r.getAction().name(), r.getTimestamp().toString()));
            }
            write(HISTORY, lines);
        } catch (IOException e) {
            throw new PersistenceException("Could not save data to '" + dir.toAbsolutePath()
                    + "': " + e.getMessage(), e);
        }
    }

    private void write(String fileName, List<String> lines) throws IOException {
        Path target = dir.resolve(fileName);
        Path temp = dir.resolve(fileName + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    // ------------------------------------------------------------------ load
    public void load(StudentRepository students, CourseRepository courses,
                     RegistrationRepository registrations) throws PersistenceException {
        warnings.clear();
        students.clear();
        courses.clear();
        registrations.clear();
        try {
            for (String[] f : read(STUDENTS)) {
                try {
                    students.add(new Student(Integer.parseInt(f[0]), f[1], f[2], f[3],
                            Integer.parseInt(f[4]), f[5], f[6]));
                } catch (Exception e) {
                    warnings.add(STUDENTS + ": skipped bad line -> " + String.join("|", f));
                }
            }
            for (String[] f : read(COURSES)) {
                try {
                    courses.add(new Course(f[0], f[1], f[2], Integer.parseInt(f[3]), Integer.parseInt(f[4])));
                } catch (Exception e) {
                    warnings.add(COURSES + ": skipped bad line -> " + String.join("|", f));
                }
            }
            for (String[] f : read(REGISTRATIONS)) {
                try {
                    int studentId = Integer.parseInt(f[0]);
                    if (students.existsById(studentId) && courses.existsById(f[1])) {
                        registrations.add(studentId, f[1]);
                    } else {
                        warnings.add(REGISTRATIONS + ": ignored unknown student/course -> " + String.join("|", f));
                    }
                } catch (Exception e) {
                    warnings.add(REGISTRATIONS + ": skipped bad line -> " + String.join("|", f));
                }
            }
            for (String[] f : read(HISTORY)) {
                try {
                    registrations.addHistory(new RegistrationRecord(Integer.parseInt(f[0]), f[1],
                            RegistrationRecord.Action.valueOf(f[2]), LocalDateTime.parse(f[3])));
                } catch (Exception e) {
                    warnings.add(HISTORY + ": skipped bad line -> " + String.join("|", f));
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Could not read data from '" + dir.toAbsolutePath()
                    + "': " + e.getMessage(), e);
        }
    }

    private List<String[]> read(String fileName) throws IOException {
        List<String[]> rows = new ArrayList<>();
        Path file = dir.resolve(fileName);
        if (!Files.exists(file)) {
            return rows;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.trim().isEmpty() && !line.startsWith("#")) {
                rows.add(line.split("\\|", -1));
            }
        }
        return rows;
    }
}
