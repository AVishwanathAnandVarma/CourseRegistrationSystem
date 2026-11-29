package crs.repository;

import crs.model.RegistrationRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Stores who is registered for what:
 *  - HashMap<Integer, HashSet<String>> : student ID -> set of course IDs.
 *    A HashSet cannot hold duplicates, so a student can never register twice for one course.
 *  - ArrayList<RegistrationRecord>     : chronological history of register/drop events.
 */
public class RegistrationRepository {
    private final HashMap<Integer, HashSet<String>> enrollments = new HashMap<>();
    private final ArrayList<RegistrationRecord> history = new ArrayList<>();

    public boolean isRegistered(int studentId, String courseId) {
        HashSet<String> set = enrollments.get(studentId);
        return set != null && set.contains(courseId);
    }

    /** @return false if the pair already existed (HashSet.add returns false for duplicates). */
    public boolean add(int studentId, String courseId) {
        return enrollments.computeIfAbsent(studentId, k -> new HashSet<>()).add(courseId);
    }

    /** @return false if the student was not registered for that course. */
    public boolean remove(int studentId, String courseId) {
        HashSet<String> set = enrollments.get(studentId);
        if (set == null || !set.remove(courseId)) {
            return false;
        }
        if (set.isEmpty()) {
            enrollments.remove(studentId);
        }
        return true;
    }

    /** Read-only view of the course IDs of one student (empty set if none). */
    public Set<String> coursesOf(int studentId) {
        HashSet<String> set = enrollments.get(studentId);
        return set == null ? Collections.<String>emptySet() : Collections.unmodifiableSet(set);
    }

    /** Removes every enrolment and history entry of a student (used when the student is deleted). */
    public void removeStudent(int studentId) {
        enrollments.remove(studentId);
        Iterator<RegistrationRecord> it = history.iterator();
        while (it.hasNext()) {
            if (it.next().getStudentId() == studentId) {
                it.remove();
            }
        }
    }

    /** Removes a course from every student's set (used when the course is deleted). */
    public void removeCourse(String courseId) {
        Iterator<Map.Entry<Integer, HashSet<String>>> it = enrollments.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, HashSet<String>> entry = it.next();
            entry.getValue().remove(courseId);
            if (entry.getValue().isEmpty()) {
                it.remove();
            }
        }
    }

    /** Student IDs registered in the given course. */
    public List<Integer> studentsIn(String courseId) {
        List<Integer> result = new ArrayList<>();
        for (Map.Entry<Integer, HashSet<String>> e : enrollments.entrySet()) {
            if (e.getValue().contains(courseId)) {
                result.add(e.getKey());
            }
        }
        Collections.sort(result);
        return result;
    }

    public int totalEnrollments() {
        int total = 0;
        for (HashSet<String> set : enrollments.values()) {
            total += set.size();
        }
        return total;
    }

    public Map<Integer, HashSet<String>> snapshot() { return Collections.unmodifiableMap(enrollments); }

    public void addHistory(RegistrationRecord r) { history.add(r); }

    public List<RegistrationRecord> historyOf(int studentId) {
        List<RegistrationRecord> result = new ArrayList<>();
        for (RegistrationRecord r : history) {
            if (r.getStudentId() == studentId) {
                result.add(r);
            }
        }
        return result;
    }

    public List<RegistrationRecord> allHistory() { return new ArrayList<>(history); }

    public void clear() {
        enrollments.clear();
        history.clear();
    }
}
