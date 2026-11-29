package crs.ui;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.model.Admin;
import crs.model.Course;
import crs.model.Person;
import crs.model.RegistrationRecord;
import crs.model.Student;
import crs.service.ReportService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard. POLYMORPHISM in action: the same page asks the logged-in Person for its role
 * and shows either a student profile view or an administrator overview.
 */
public class DashboardPanel extends JPanel implements Refreshable {
    private final AppController controller;
    private final Person user;

    public DashboardPanel(AppController controller, Person user) {
        this.controller = controller;
        this.user = user;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
    }

    @Override
    public void refresh() {
        removeAll();
        if (user instanceof Admin) {
            buildAdminView();
        } else {
            buildStudentView();
        }
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------- student
    private void buildStudentView() {
        Student s;
        try {
            s = controller.getStudent(user.getId());
        } catch (AppException e) {
            add(new JLabel("Student record not found."), BorderLayout.CENTER);
            return;
        }
        add(UiKit.pageHeader("Hello, " + firstName(s.getName()) + "!", "Here is your registration summary"), BorderLayout.NORTH);

        List<Course> mine = controller.getRegisteredCourses(s.getId());
        int credits = controller.getTotalCredits(s.getId());
        int open = controller.getAvailableCourses().size();

        JPanel stats = UiKit.transparent(new GridLayout(1, 3, 16, 0));
        stats.add(UiKit.statCard("REGISTERED COURSES", String.valueOf(mine.size()), Theme.ACCENT));
        stats.add(UiKit.statCard("TOTAL CREDITS", String.valueOf(credits), Theme.SUCCESS));
        stats.add(UiKit.statCard("COURSES WITH FREE SEATS", String.valueOf(open), Theme.WARNING));

        JPanel profile = UiKit.card(new BorderLayout(0, 14));
        profile.setPreferredSize(new Dimension(300, 0));
        profile.add(avatar(s.getName()), BorderLayout.NORTH);
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        addDetail(details, "Student ID", String.valueOf(s.getId()));
        addDetail(details, "Name", s.getName());
        addDetail(details, "Email", s.getEmail());
        addDetail(details, "Department", s.getDepartment());
        addDetail(details, "Semester", String.valueOf(s.getSemester()));
        addDetail(details, "Phone", s.getPhone());
        profile.add(details, BorderLayout.CENTER);

        DefaultTableModel cm = UiKit.model("Course ID", "Course name", "Instructor", "Credits");
        List<Object[]> rows = new ArrayList<>();
        for (Course c : mine) {
            rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCredits()});
        }
        UiKit.fill(cm, rows);
        JTable ct = UiKit.table(cm);
        UiKit.setColumnWidths(ct, 80, 240, 160, 60);

        DefaultTableModel hm = UiKit.model("When", "Course", "Action");
        List<Object[]> hrows = new ArrayList<>();
        int shown = 0;
        for (RegistrationRecord r : controller.getHistory(s.getId())) {
            if (shown++ == 6) break;
            hrows.add(new Object[]{r.getShortTime(), r.getCourseId(), r.getAction().name()});
        }
        UiKit.fill(hm, hrows);
        JTable ht = UiKit.table(hm);
        UiKit.setColumnRenderer(ht, 2, new UiKit.StatusRenderer());

        JPanel right = UiKit.transparent(new GridLayout(2, 1, 0, 16));
        right.add(UiKit.section("My registered courses", UiKit.scroll(ct)));
        right.add(UiKit.section("Recent activity", UiKit.scroll(ht)));

        JPanel lower = UiKit.transparent(new BorderLayout(16, 0));
        lower.add(profile, BorderLayout.WEST);
        lower.add(right, BorderLayout.CENTER);

        JPanel center = UiKit.transparent(new BorderLayout(0, 16));
        center.add(stats, BorderLayout.NORTH);
        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    // --------------------------------------------------------------- admin
    private void buildAdminView() {
        add(UiKit.pageHeader("Administrator Dashboard", "Overview of students, courses and enrolments"), BorderLayout.NORTH);
        ReportService rs = controller.reports();

        JPanel stats = UiKit.transparent(new GridLayout(1, 5, 14, 0));
        stats.add(UiKit.statCard("STUDENTS", String.valueOf(rs.totalStudents()), Theme.ACCENT));
        stats.add(UiKit.statCard("COURSES", String.valueOf(rs.totalCourses()), new Color(0x0891B2)));
        stats.add(UiKit.statCard("ENROLMENTS", String.valueOf(rs.totalEnrollments()), Theme.SUCCESS));
        stats.add(UiKit.statCard("FULL COURSES", String.valueOf(rs.fullCourses().size()), Theme.DANGER));
        stats.add(UiKit.statCard("FREE SEATS", String.valueOf(rs.totalAvailableSeats()), Theme.WARNING));

        DefaultTableModel om = UiKit.model("ID", "Course name", "Filled", "Occupancy");
        List<Object[]> rows = new ArrayList<>();
        for (Object[] r : rs.courseWiseRows()) {
            rows.add(new Object[]{r[0], r[1], r[4] + " / " + r[3], r[6]});
        }
        UiKit.fill(om, rows);
        JTable ot = UiKit.table(om);
        UiKit.setColumnRenderer(ot, 3, new UiKit.BarRenderer());
        UiKit.setColumnWidths(ot, 70, 240, 80, 120);

        DefaultTableModel am = UiKit.model("When", "Student", "Course", "Action");
        List<Object[]> arows = new ArrayList<>();
        for (RegistrationRecord r : controller.getRecentHistory(8)) {
            String student;
            try {
                student = controller.getStudent(r.getStudentId()).getName();
            } catch (AppException e) {
                student = "ID " + r.getStudentId();
            }
            arows.add(new Object[]{r.getShortTime(), student, r.getCourseId(), r.getAction().name()});
        }
        UiKit.fill(am, arows);
        JTable at = UiKit.table(am);
        UiKit.setColumnRenderer(at, 3, new UiKit.StatusRenderer());
        UiKit.setColumnWidths(at, 110, 140, 70, 110);

        JPanel lower = UiKit.transparent(new GridLayout(1, 2, 16, 0));
        lower.add(UiKit.section("Course occupancy", UiKit.scroll(ot)));
        lower.add(UiKit.section("Recent registration activity", UiKit.scroll(at)));

        JPanel center = UiKit.transparent(new BorderLayout(0, 16));
        center.add(stats, BorderLayout.NORTH);
        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------- helpers
    private static String firstName(String full) {
        int i = full.indexOf(' ');
        return i < 0 ? full : full.substring(0, i);
    }

    private static void addDetail(JPanel p, String label, String value) {
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(Theme.bold(11));
        l.setForeground(Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel v = new JLabel(value);
        v.setFont(Theme.plain(14));
        v.setForeground(Theme.TEXT);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(v);
        p.add(Box.createVerticalStrut(10));
    }

    /** Circle with the student's initial, plus the name underneath. */
    private static JComponent avatar(String name) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int d = 64;
                int x = 0;
                g2.setColor(Theme.ACCENT);
                g2.fillOval(x, 0, d, d);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.bold(28));
                String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
                int w = g2.getFontMetrics().stringWidth(initial);
                g2.drawString(initial, x + (d - w) / 2, 43);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(64, 70));
        return p;
    }
}
