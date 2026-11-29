package crs.model;

/** INHERITANCE + POLYMORPHISM: an administrator who manages students and courses. */
public class Admin extends Person {
    private final String username;

    public Admin(int id, String name, String email, String username) {
        super(id, name, email);
        this.username = username;
    }

    public String getUsername() { return username; }

    @Override
    public String getRole() { return "Administrator"; }

    @Override
    public String getSummary() { return getName() + " | System Administrator"; }
}
