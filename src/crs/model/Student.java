package crs.model;

/** INHERITANCE: a Student is a Person with academic details. */
public class Student extends Person {
    private String department;
    private int semester;
    private String phone;
    private String password;

    public Student(int id, String name, String email, String department,
                   int semester, String phone, String password) {
        super(id, name, email);
        this.department = department;
        this.semester = semester;
        this.phone = phone;
        this.password = password;
    }

    public String getDepartment() { return department; }
    public int getSemester() { return semester; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public void setDepartment(String department) { this.department = department; }
    public void setSemester(int semester) { this.semester = semester; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public String getSummary() {
        return getName() + " | " + department + " | Semester " + semester;
    }
}
