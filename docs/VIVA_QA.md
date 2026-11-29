# Viva Questions and Answers

## Collections
**1. Why ArrayList *and* HashMap for students?** ArrayList keeps order for display; HashMap finds a student by ID in O(1). Using both gives fast display and fast search.

**2. Why `HashMap<Integer, HashSet<String>>` for registrations?** One student has many courses. The map key is the student ID, the value is the set of course IDs. The HashSet cannot hold duplicates, so duplicate registration is impossible by design.

**3. How does the HashSet prevent duplicates?** `HashSet.add()` returns `false` if the element exists. We also check `contains()` first to give a clear error message.

**4. Difference between ArrayList and LinkedList?** ArrayList = dynamic array, fast index access; LinkedList = nodes, fast insert/delete in the middle. We mostly read, so ArrayList.

**5. How does a HashMap work internally?** It computes `hashCode()` of the key, picks a bucket, and uses `equals()` to find the entry. Average O(1) for get/put.

**6. Why use Iterator?** To traverse and *safely remove* while looping (`it.remove()`). Removing inside a for-each loop throws `ConcurrentModificationException`.

**7. What is Comparator and where is it used?** An object defining a sort order. `CourseComparators` sorts courses by ID, name, credits, seats, instructor; used in `list.sort(comparator)`.

**8. Comparable vs Comparator?** Comparable = one natural order inside the class (`compareTo`); Comparator = any number of external orders. We needed many orders, so Comparator.

**9. HashMap vs HashSet vs ArrayList?** HashMap = key->value; HashSet = unique values; ArrayList = ordered, duplicates allowed.

**10. Why `equals()` and `hashCode()` in `Person` and `Course`?** So objects with the same ID are treated as equal in collections.

## OOP
**11. Where is encapsulation used?** Private fields with getters; `Course.enrolled` can only change through `enroll()`/`drop()`.

**12. Inheritance example?** `Student extends Person`, `Admin extends Person`, `RegisterPanel extends StudentContextPanel`, exceptions extend `AppException`.

**13. Polymorphism example?** `person.getRole()` returns "Student" or "Administrator" depending on the actual object (runtime/overriding polymorphism).

**14. Abstraction example?** `Person` is abstract with abstract `getRole()`; `Refreshable` is an interface.

**15. Checked vs unchecked exceptions?** Checked must be handled/declared (our `AppException` family) - forces the UI to handle errors; unchecked (RuntimeException) are programming errors.

**16. Why custom exceptions?** Clear meaning (`CourseFullException`) and messages that can be shown directly to the user.

## Design
**17. Why layers (model/service/repository/controller/ui)?** Separation of concerns: change the storage or the UI without touching business rules.

**18. What does the controller do?** It is the single entry point for the UI and saves the files after every successful change.

**19. How is persistence done?** `FileDataStore` writes four text files with `|` separators and reloads them at start-up. After loading, `enrolled` counters are rebuilt from the registration sets.

**20. How do you stop the app from crashing?** `Validator` checks all input; services throw specific exceptions; the UI catches `AppException` and shows a dialog; bad file lines are skipped.

**21. How is the student ID generated?** Largest existing ID + 1, starting from 1001.

**22. What happens when a student is deleted?** All their seats are freed (`course.drop()`), their registrations and history are removed.

**23. What happens when a course is deleted?** It is removed from every student's HashSet using an Iterator over the map entries.

**24. Time complexity?** Lookup by ID: O(1). Duplicate check: O(1). Listing/sorting courses: O(n log n). Credits: O(k) for k registered courses.

**25. How would you move to a database?** Replace `FileDataStore` and repositories with JDBC/DAO classes; services, controller and UI stay unchanged.

**26. Limitations?** Plain-text passwords, single user at a time, text-file storage.
