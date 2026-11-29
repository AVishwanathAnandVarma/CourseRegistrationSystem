# Course Registration System Using Java Collection Framework
**Project-Based Learning (PBL) Report** &nbsp;|&nbsp; B.Tech Computer Science

---
## 1. Abstract
This project is a desktop Course Registration System built in Java 17 with a Swing GUI. Students can browse courses, register, drop courses and see their credits and history; an administrator manages students and courses and views reports. All data is held in Java Collection Framework structures (`ArrayList`, `HashMap`, `HashSet`) and persisted to text files, so no database is needed. The project demonstrates Collections, OOP (encapsulation, inheritance, polymorphism, abstraction), exception handling, file handling and layered architecture.

## 2. Introduction
Course registration in many colleges is still done on paper or spreadsheets, which causes duplicate entries, over-enrolment and slow updates. A small software system with the right data structures solves these problems and is an ideal way to practise the Java Collection Framework.

## 3. Problem Statement
Design and implement a system that lets students register for and drop courses while guaranteeing: no duplicate registration, no enrolment beyond capacity, accurate seat counts, and quick lookup of students and courses.

## 4. Objectives
1. Apply `ArrayList`, `HashMap`, `HashSet`, `Iterator` and `Comparator` in a real application.
2. Implement student, course, registration, dropping, dashboard and report modules.
3. Apply OOP principles and custom exception handling.
4. Provide a modern, validated, crash-free GUI.
5. Persist data using file handling.

## 5. Existing System
Manual / spreadsheet based: slow searching, duplicate and inconsistent records, no automatic seat tracking, no instant reports, error-prone credit calculation.

## 6. Proposed System
Automated application with O(1) lookups, a `HashSet` that makes duplicates impossible, automatic seat counters, instant reports, role-based screens (Student / Admin), input validation and file persistence.

## 7. Software Requirements
| Item | Requirement |
|---|---|
| Language | Java 17 or later (tested on 21) |
| GUI | Java Swing (Nimbus look and feel) |
| IDE | VS Code / IntelliJ IDEA / Eclipse / terminal |
| OS | Windows, Linux, macOS |
| Libraries | None (JDK only) |

## 8. Hardware Requirements
Any PC with 2 GB RAM, 100 MB free disk, 1280x720 display (Dual-core CPU or better).

## 9. System Architecture
Layered architecture with strict separation of concerns:

```
 UI (Swing)  ->  Controller  ->  Service  ->  Repository (Collections)  ->  Files
 ui              controller      service      repository                     data/*.txt
                       model, utility, exception are used by all layers
```
| Layer | Responsibility |
|---|---|
| `ui` | Screens, tables, dialogs. Never touches repositories. |
| `controller` | `AppController`: single entry point; saves files after every change. |
| `service` | Business rules and validation (duplicate check, capacity check, credits). |
| `repository` | Owns the collections; `FileDataStore` reads/writes files. |
| `model` | Plain objects: `Person`, `Student`, `Admin`, `Course`, `RegistrationRecord`. |
| `utility` | `Validator`, `CourseComparators`, `SampleData`. |

## 10. Module Description
| Module | What it does | Main classes |
|---|---|---|
| A. Student management | Add (auto ID from 1001), display, search by ID, update, delete | `StudentService`, `StudentManagementPanel` |
| B. Course management | Add, display, search by ID, update, delete, capacity, available seats | `CourseService`, `CourseManagementPanel` |
| C. Registration | Verify student, verify course, block duplicates, block full courses, confirmation dialog | `RegistrationService.register`, `RegisterPanel` |
| D. Dropping | Block unregistered drops, free the seat, update history | `RegistrationService.drop`, `MyCoursesPanel` |
| E. Dashboard | Profile, registered courses, total credits, history | `DashboardPanel`, `MyCoursesPanel` |
| F. Reports | Totals, course-wise enrolment, full courses, free seats, student-wise details, text export | `ReportService`, `ReportsPanel` |
| Login | Student ID + password, or admin | `AuthService`, `LoginPanel` |

## 11. Java Collection Framework Concepts - where and why
| Collection | Where | Why |
|---|---|---|
| `ArrayList<Student>` | `StudentRepository.students` | Ordered list for displaying all students in tables. |
| `ArrayList<Course>` | `CourseRepository.courses` | Ordered list for the catalogue; easy to sort with `Comparator`. |
| `HashMap<Integer, Student>` | `StudentRepository.studentMap` | O(1) lookup by student ID (login, register, search). |
| `HashMap<String, Course>` | `CourseRepository.courseMap` | O(1) lookup by course ID such as `CS101`. |
| `HashMap<Integer, HashSet<String>>` | `RegistrationRepository.enrollments` | Student ID -> set of registered course IDs (the relationship). |
| `HashSet<String>` | value of the map above | A set cannot contain duplicates, so `add()` returning `false` means "already registered". |
| `Iterator` | `StudentRepository.remove`, `emailInUse`, `RegistrationRepository.removeCourse`, `RegistrationService.getCoursesOf`, `CataloguePanel.refresh` | Traversal and **safe removal while looping** (`it.remove()`). |
| `Comparator` | `CourseComparators` (by ID, name, credits, seats, instructor) | Sorting the catalogue without changing the `Course` class. |
| `ArrayList<RegistrationRecord>` | `RegistrationRepository.history` | Chronological history of register/drop events. |

## 12. OOP Concepts
| Concept | Example |
|---|---|
| Encapsulation | `Course` keeps `enrolled` private; only `enroll()`/`drop()` change it. |
| Inheritance | `Student` and `Admin` extend `Person`; `RegisterPanel`/`MyCoursesPanel` extend `StudentContextPanel`; all exceptions extend `AppException`. |
| Polymorphism | `Person.getRole()` / `getSummary()` behave differently for `Student` and `Admin`; `DashboardPanel` shows a different view per role. |
| Abstraction | `Person` and `StudentContextPanel` are abstract; `Refreshable` is an interface. |
| Classes/Objects, Constructors | Every model class has a constructor that initialises all fields. |
| Exception handling | Checked `ValidationException`, `DuplicateEntryException`, `NotFoundException`, `CourseFullException`, `RegistrationException`, `AuthenticationException`, `PersistenceException`; the UI catches `AppException` and shows a dialog. |

## 13. Class Diagram
```mermaid
classDiagram
  class Person { <<abstract>> -int id -String name -String email +getRole()* +getSummary()* }
  class Student { -String department -int semester -String phone -String password }
  class Admin { -String username }
  class Course { -String id -String name -String instructor -int credits -int capacity -int enrolled +enroll() +drop() +getAvailableSeats() }
  class RegistrationRecord { -int studentId -String courseId -Action action -LocalDateTime timestamp }
  Person <|-- Student
  Person <|-- Admin
  class StudentRepository { -ArrayList~Student~ students -HashMap~Integer,Student~ studentMap }
  class CourseRepository { -ArrayList~Course~ courses -HashMap~String,Course~ courseMap }
  class RegistrationRepository { -HashMap~Integer,HashSet~String~~ enrollments -ArrayList~RegistrationRecord~ history }
  class FileDataStore { +save() +load() }
  class StudentService
  class CourseService
  class RegistrationService { +register() +drop() +getTotalCredits() }
  class ReportService
  class AuthService
  class AppController
  StudentRepository o-- Student
  CourseRepository o-- Course
  RegistrationRepository o-- RegistrationRecord
  StudentService --> StudentRepository
  CourseService --> CourseRepository
  RegistrationService --> StudentRepository
  RegistrationService --> CourseRepository
  RegistrationService --> RegistrationRepository
  ReportService --> RegistrationService
  AppController --> StudentService
  AppController --> CourseService
  AppController --> RegistrationService
  AppController --> ReportService
  AppController --> AuthService
  AppController --> FileDataStore
```

## 14. Flowchart - Course Registration
```mermaid
flowchart TD
  A([Start]) --> B[Select student and enter Course ID]
  B --> C{Course ID valid and exists?}
  C -- No --> X1[Show: Invalid course ID] --> Z([End])
  C -- Yes --> D{Student exists?}
  D -- No --> X2[Show: Student not found] --> Z
  D -- Yes --> E{Already registered? HashSet.contains}
  E -- Yes --> X3[Show: Duplicate registration] --> Z
  E -- No --> F{Seat available?}
  F -- No --> X4[Show: Course is full] --> Z
  F -- Yes --> G[enrolled++ and add courseId to HashSet]
  G --> H[Add REGISTERED history record]
  H --> I[Save files]
  I --> J[Show confirmation] --> Z
```

## 15. Algorithms
**Register(studentId, courseId)**
1. Find student in `studentMap`; if null -> `NotFoundException`.
2. Find course in `courseMap`; if null -> `NotFoundException`.
3. If `enrollments[studentId]` contains courseId -> `DuplicateEntryException`.
4. If `enrolled >= capacity` -> `CourseFullException`; else `enrolled++`.
5. Add courseId to the student's `HashSet`; append a `REGISTERED` record; save files.

**Drop(studentId, courseId)**
1. Verify student and course exist.
2. If the set does not contain courseId -> `RegistrationException`.
3. Remove it from the set; `enrolled--`; append a `DROPPED` record; save files.

**Total credits** = sum of `credits` of every course in the student's `HashSet` (traversed with an Iterator).

**Next student ID** = (largest existing ID) + 1, starting at 1001.

**Load on start-up**: read the 4 files -> fill repositories -> recompute each course's `enrolled` from the registration sets (so seat counts can never be out of sync).

## 16. Data files (`data/`)
| File | Format |
|---|---|
| students.txt | `id|name|email|department|semester|phone|password` |
| courses.txt | `id|name|instructor|credits|capacity` |
| registrations.txt | `studentId|courseId` |
| history.txt | `studentId|courseId|REGISTERED/DROPPED|timestamp` |

## 17. Sample Screenshots
| | |
|---|---|
| ![Login](screenshots/01_login.png) Login | ![Student dashboard](screenshots/02_student_dashboard.png) Student dashboard |
| ![Catalogue](screenshots/03_course_catalogue.png) Course catalogue | ![Register](screenshots/04_register_course.png) Registration page |
| ![My courses](screenshots/05_my_registered_courses.png) My registered courses | ![Admin](screenshots/06_admin_dashboard.png) Admin dashboard |
| ![Manage courses](screenshots/07_manage_courses.png) Course management | ![Manage students](screenshots/08_manage_students.png) Student management |
| ![Reports](screenshots/09_reports.png) Reports | ![Registrations](screenshots/10_admin_registrations.png) Admin registrations |

## 18. Test Cases (all automated - `scripts/test.sh`)
| ID | Area | Expected result | Status |
|---|---|---|---|
| TC01 | Student registration | Unique sequential IDs 1001, 1002 | Pass |
| TC02 | Student validation | Empty name, bad email/phone/semester, `|` char, duplicate email rejected | Pass |
| TC03 | Course creation | ID upper-cased, all seats free | Pass |
| TC04 | Course validation | Duplicate ID, bad ID, credits 0, capacity -5, empty name rejected | Pass |
| TC05 | Course search | Found case-insensitively; unknown ID -> NotFound | Pass |
| TC06 | Successful enrollment | Seats -1, in HashSet, history added | Pass |
| TC07 | Duplicate prevention | Second attempt rejected, seats unchanged | Pass |
| TC08 | Capacity validation | Full course rejects the next student | Pass |
| TC09 | Dropping | Seat freed, DROPPED history | Pass |
| TC10 | Drop unregistered | `RegistrationException` | Pass |
| TC11 | Seat availability | Seat count follows every register/drop | Pass |
| TC12 | Credit calculation | 0 -> 9 -> 6 credits | Pass |
| TC13 | Invalid IDs | Unknown student/course, empty/malformed course ID rejected | Pass |
| TC14 | Capacity update | Cannot go below current enrolment | Pass |
| TC15 | Delete student/course | Seats freed / registrations removed | Pass |
| TC16 | Student update | Validated, ID unchanged | Pass |
| TC17 | Persistence | Data and seat counts survive restart | Pass |
| TC18 | Corrupt file | Bad line skipped, no crash | Pass |
| TC19 | Login | Valid/invalid for both roles | Pass |
| TC20 | Comparator | Sorting by ID/name/credits/seats | Pass |
| TC21 | Reports | Totals, full courses, free seats | Pass |
| TC22 | Sample data | >=10 students, >=8 courses, one full | Pass |

## 19. Conclusion
The system meets all stated objectives: it uses every required collection type in a meaningful way, enforces all business rules, validates every input, persists data to files and presents a clean role-based GUI. The layered design keeps each class small and testable.

## 20. Future Scope
* Replace text files with a database (JDBC/MySQL) - only `FileDataStore` needs to change.
* Hash passwords (e.g. SHA-256/BCrypt); password-change screen.
* Prerequisites, time-table clash detection, waiting list for full courses.
* Maximum credits per semester; semester-wise registration windows.
* Email notifications, PDF transcripts, web version (Spring Boot).
