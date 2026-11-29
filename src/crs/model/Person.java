package crs.model;

/**
 * ABSTRACTION: a generic person who can log in. Concrete roles (Student, Admin)
 * extend this class and provide their own role name and summary (POLYMORPHISM).
 * ENCAPSULATION: all fields are private and exposed through getters/setters.
 */
public abstract class Person {
    private final int id;
    private String name;
    private String email;

    protected Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    /** Role shown in the UI, e.g. "Student" or "Administrator". */
    public abstract String getRole();

    /** One-line description of the person; each subclass formats it differently. */
    public abstract String getSummary();

    @Override
    public String toString() { return id + " - " + name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Person) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }
}
