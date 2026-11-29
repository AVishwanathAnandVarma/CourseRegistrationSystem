package crs.ui;

import crs.controller.AppController;
import crs.model.Admin;
import crs.model.Person;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Main screen content: dark sidebar for navigation + a CardLayout that swaps between pages. */
public class MainPanel extends JPanel {
    private final AppController controller;
    private final Person user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Refreshable> pages = new LinkedHashMap<>();
    private final Map<String, UiKit.NavButton> navButtons = new LinkedHashMap<>();
    private final JPanel navList = new JPanel();

    public MainPanel(AppController controller, Person user, Runnable onLogout) {
        super(new BorderLayout());
        this.controller = controller;
        this.user = user;
        setPreferredSize(new Dimension(1240, 780));

        boolean admin = user instanceof Admin;     // the role decides which pages exist
        content.setBackground(Theme.BG);

        JPanel sidebar = buildSidebar(admin, onLogout);

        addPage("dashboard", "Dashboard", new DashboardPanel(controller, user));
        addPage("catalogue", "Course Catalogue", new CataloguePanel(controller));
        addPage("register", "Register Course", new RegisterPanel(controller, user));
        addPage("mycourses", admin ? "Registrations" : "My Registered Courses", new MyCoursesPanel(controller, user));
        if (admin) {
            addPage("manageCourses", "Manage Courses", new CourseManagementPanel(controller));
            addPage("manageStudents", "Manage Students", new StudentManagementPanel(controller));
            addPage("reports", "Reports", new ReportsPanel(controller));
        }
        // sidebar buttons are created after pages are known
        for (Map.Entry<String, UiKit.NavButton> e : navButtons.entrySet()) {
            navList.add(e.getValue());
            navList.add(Box.createVerticalStrut(4));
        }

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        navigate("dashboard");
    }

    private void addPage(String key, String label, JPanel page) {
        pages.put(key, (Refreshable) page);
        content.add(page, key);
        UiKit.NavButton b = new UiKit.NavButton(label);
        b.addActionListener(e -> navigate(key));
        navButtons.put(key, b);
    }

    public void navigate(String key) {
        pages.get(key).refresh();
        cards.show(content, key);
        for (Map.Entry<String, UiKit.NavButton> e : navButtons.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
    }

    private JPanel buildSidebar(boolean admin, Runnable onLogout) {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(236, 0));

        // --- brand + user
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(24, 20, 16, 16));
        JLabel brand = new JLabel("Course Registration");
        brand.setFont(Theme.bold(17));
        brand.setForeground(Color.WHITE);
        JLabel role = new JLabel(user.getRole() + " portal");
        role.setFont(Theme.plain(12));
        role.setForeground(new Color(0xA5B4FC));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        role.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(brand);
        top.add(Box.createVerticalStrut(2));
        top.add(role);

        // --- nav list (filled by constructor)
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(8, 12, 8, 12));

        // --- user card + logout
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(12, 20, 22, 16));
        JLabel name = new JLabel(user.getName());
        name.setFont(Theme.bold(13));
        name.setForeground(Color.WHITE);
        JLabel id = new JLabel(admin ? "Administrator" : "Student ID " + user.getId());
        id.setFont(Theme.plain(12));
        id.setForeground(new Color(0xA5B4FC));
        JButton logout = UiKit.secondary("Log out");
        logout.addActionListener(e -> onLogout.run());
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        id.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(name);
        bottom.add(Box.createVerticalStrut(2));
        bottom.add(id);
        bottom.add(Box.createVerticalStrut(12));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(logout);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(row);

        side.add(top, BorderLayout.NORTH);
        side.add(navList, BorderLayout.CENTER);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }
}
