package crs.repository;

import crs.exception.DuplicateEntryException;
import crs.model.Student;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Stores students in TWO collections:
 *  - ArrayList<Student>        : keeps insertion order, used for listing/displaying.
 *  - HashMap<Integer,Student>  : O(1) lookup by student ID.
 */
public class StudentRepository {
    private static final int FIRST_ID = 1001;

    private final ArrayList<Student> students = new ArrayList<>();
    private final HashMap<Integer, Student> studentMap = new HashMap<>();

    public void add(Student s) throws DuplicateEntryException {
        if (studentMap.containsKey(s.getId())) {
            throw new DuplicateEntryException("Student ID " + s.getId() + " already exists.");
        }
        students.add(s);
        studentMap.put(s.getId(), s);
    }

    public Student findById(int id) { return studentMap.get(id); }

    public boolean existsById(int id) { return studentMap.containsKey(id); }

    /** True when another student (not excludeId) already uses this email. Uses an Iterator. */
    public boolean emailInUse(String email, int excludeId) {
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            Student s = it.next();
            if (s.getId() != excludeId && s.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    /** Removes from both collections; Iterator.remove() is the safe way to delete while traversing. */
    public boolean remove(int id) {
        if (studentMap.remove(id) == null) {
            return false;
        }
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                break;
            }
        }
        return true;
    }

    /** Next unique ID = (largest existing ID) + 1, starting at 1001. */
    public int nextId() {
        int max = FIRST_ID - 1;
        for (Map.Entry<Integer, Student> e : studentMap.entrySet()) {
            max = Math.max(max, e.getKey());
        }
        return max + 1;
    }

    public List<Student> findAll() { return new ArrayList<>(students); }

    public int count() { return students.size(); }

    public void clear() {
        students.clear();
        studentMap.clear();
    }
}
