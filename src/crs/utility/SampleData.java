package crs.utility;

import crs.exception.AppException;
import crs.service.CourseService;
import crs.service.RegistrationService;
import crs.service.StudentService;

/** Loads 10 students, 10 courses and some registrations the first time the app runs. */
public final class SampleData {
    private SampleData() { }

    public static void load(StudentService students, CourseService courses,
                            RegistrationService registrations) throws AppException {
        // id, name, instructor, credits, capacity
        courses.addCourse("CS101", "Programming in Java", "Dr. Ananya Rao", "4", "40");
        courses.addCourse("CS102", "Data Structures", "Prof. Rajesh Kumar", "4", "35");
        courses.addCourse("CS201", "Database Management Systems", "Dr. Meera Iyer", "3", "30");
        courses.addCourse("CS202", "Operating Systems", "Prof. Vikram Singh", "4", "3");
        courses.addCourse("CS301", "Computer Networks", "Dr. Sunita Sharma", "3", "25");
        courses.addCourse("CS302", "Artificial Intelligence", "Dr. Arjun Reddy", "3", "20");
        courses.addCourse("CS303", "Web Technologies", "Dr. Neha Gupta", "3", "30");
        courses.addCourse("MA101", "Discrete Mathematics", "Prof. Kavita Joshi", "3", "45");
        courses.addCourse("HS101", "Technical Communication", "Ms. Priya Nair", "2", "50");
        courses.addCourse("EC101", "Digital Electronics", "Prof. Sanjay Patel", "3", "4");

        String pw = "student123";
        // name, email, department, semester, phone, password   -> IDs 1001..1010
        students.addStudent("Aarav Sharma", "aarav.sharma@college.edu", "Computer Science", "3", "9876543210", pw);
        students.addStudent("Diya Patel", "diya.patel@college.edu", "Computer Science", "3", "9876501234", pw);
        students.addStudent("Rohan Mehta", "rohan.mehta@college.edu", "Information Technology", "5", "9123456780", pw);
        students.addStudent("Ishita Reddy", "ishita.reddy@college.edu", "AI & ML", "5", "9988776655", pw);
        students.addStudent("Kabir Singh", "kabir.singh@college.edu", "Data Science", "1", "8899001122", pw);
        students.addStudent("Ananya Iyer", "ananya.iyer@college.edu", "Computer Science", "7", "7001234567", pw);
        students.addStudent("Vihaan Gupta", "vihaan.gupta@college.edu", "Electronics", "3", "9012345678", pw);
        students.addStudent("Meera Nair", "meera.nair@college.edu", "AI & ML", "7", "8123456789", pw);
        students.addStudent("Arjun Verma", "arjun.verma@college.edu", "Information Technology", "5", "9345678901", pw);
        students.addStudent("Sneha Kapoor", "sneha.kapoor@college.edu", "Data Science", "1", "9567890123", pw);

        // some registrations (CS202 gets full: capacity 3)
        int[][] plan = {
                {1001, 0, 1, 2, 7}, {1002, 0, 1, 3, 8}, {1003, 2, 3, 4, 6}, {1004, 5, 2, 7, 8},
                {1005, 0, 7, 8, -1}, {1006, 4, 5, 3, -1}, {1007, 9, 7, 8, -1}, {1008, 5, 4, 6, -1},
                {1009, 2, 3, 4, 9}, {1010, 0, 8, 7, -1}
        };
        String[] ids = {"CS101", "CS102", "CS201", "CS202", "CS301", "CS302", "CS303", "MA101", "HS101", "EC101"};
        for (int[] row : plan) {
            for (int i = 1; i < row.length; i++) {
                if (row[i] >= 0) {
                    try {
                        registrations.register(row[0], ids[row[i]]);
                    } catch (AppException ignored) {
                        // a full / duplicate sample enrolment is simply skipped
                    }
                }
            }
        }
    }
}
