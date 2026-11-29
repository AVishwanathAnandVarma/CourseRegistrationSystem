package crs.service;

import crs.exception.AppException;
import crs.exception.NotFoundException;
import crs.model.Course;
import crs.repository.CourseRepository;
import crs.utility.CourseComparators;
import crs.utility.Validator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/** Business rules for course records. */
public class CourseService {
    private final CourseRepository repo;
    private final RegistrationService registrationService;

    public CourseService(CourseRepository repo, RegistrationService registrationService) {
        this.repo = repo;
        this.registrationService = registrationService;
    }

    public Course addCourse(String id, String name, String instructor, String credits, String capacity)
            throws AppException {
        String cid = Validator.courseId(id);
        String n = Validator.courseName(name);
        String ins = Validator.personName("Instructor", instructor);
        int cr = Validator.integer("Credits", credits, 1, 6);
        int cap = Validator.integer("Capacity", capacity, 1, 500);
        Course c = new Course(cid, n, ins, cr, cap);
        repo.add(c);                    // throws DuplicateEntryException for an existing ID
        return c;
    }

    public Course updateCourse(String id, String name, String instructor, String credits, String capacity)
            throws AppException {
        Course c = getById(id);
        String n = Validator.courseName(name);
        String ins = Validator.personName("Instructor", instructor);
        int cr = Validator.integer("Credits", credits, 1, 6);
        int cap = Validator.integer("Capacity", capacity, 1, 500);
        c.setCapacity(cap);             // validates against current enrolment first
        c.setName(n);
        c.setInstructor(ins);
        c.setCredits(cr);
        return c;
    }

    public void deleteCourse(String id) throws AppException {
        Course c = getById(id);
        registrationService.removeCourse(c.getId());
        repo.remove(c.getId());
    }

    /** Looks a course up by ID text; unknown IDs raise NotFoundException. */
    public Course getById(String id) throws AppException {
        String cid = Validator.courseId(id);
        Course c = repo.findById(cid);
        if (c == null) {
            throw new NotFoundException("Invalid course ID: " + cid + " does not exist.");
        }
        return c;
    }

    public List<Course> getAll() { return getAll(CourseComparators.BY_ID); }

    /** Sorted copy of all courses using any Comparator. */
    public List<Course> getAll(Comparator<Course> order) {
        List<Course> list = repo.findAll();
        list.sort(order);
        return list;
    }

    /** Courses that still have free seats. */
    public List<Course> getAvailable(Comparator<Course> order) {
        List<Course> result = new ArrayList<>();
        Iterator<Course> it = getAll(order).iterator();
        while (it.hasNext()) {
            Course c = it.next();
            if (!c.isFull()) {
                result.add(c);
            }
        }
        return result;
    }

    public int count() { return repo.count(); }
}
