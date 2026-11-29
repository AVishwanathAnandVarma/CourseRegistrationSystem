package crs.repository;

import crs.exception.DuplicateEntryException;
import crs.model.Course;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * Stores courses in TWO collections:
 *  - ArrayList<Course>         : ordered list for the catalogue tables.
 *  - HashMap<String,Course>    : O(1) lookup by course ID (e.g. "CS101").
 */
public class CourseRepository {
    private final ArrayList<Course> courses = new ArrayList<>();
    private final HashMap<String, Course> courseMap = new HashMap<>();

    public void add(Course c) throws DuplicateEntryException {
        if (courseMap.containsKey(c.getId())) {
            throw new DuplicateEntryException("Course ID " + c.getId() + " already exists.");
        }
        courses.add(c);
        courseMap.put(c.getId(), c);
    }

    public Course findById(String id) { return courseMap.get(id); }

    public boolean existsById(String id) { return courseMap.containsKey(id); }

    public boolean remove(String id) {
        if (courseMap.remove(id) == null) {
            return false;
        }
        Iterator<Course> it = courses.iterator();
        while (it.hasNext()) {
            if (it.next().getId().equals(id)) {
                it.remove();
                break;
            }
        }
        return true;
    }

    public List<Course> findAll() { return new ArrayList<>(courses); }

    public int count() { return courses.size(); }

    public void clear() {
        courses.clear();
        courseMap.clear();
    }
}
