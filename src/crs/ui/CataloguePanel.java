package crs.ui;

import crs.controller.AppController;
import crs.model.Course;
import crs.utility.CourseComparators;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Course catalogue: search, sort (Comparator) and filter all courses. */
public class CataloguePanel extends JPanel implements Refreshable {
    private static final String[] SORT_NAMES = {
            "Course ID", "Course name", "Credits (high to low)", "Available seats (most first)", "Instructor"};
    private static final List<Comparator<Course>> SORTERS = List.of(
            CourseComparators.BY_ID, CourseComparators.BY_NAME, CourseComparators.BY_CREDITS_DESC,
            CourseComparators.BY_SEATS_DESC, CourseComparators.BY_INSTRUCTOR);

    private final AppController controller;
    private final JTextField searchField = UiKit.field();
    private final JComboBox<String> sortBox = UiKit.combo(SORT_NAMES);
    private final JCheckBox openOnly = new JCheckBox("Show only courses with free seats");
    private final DefaultTableModel model = UiKit.model(
            "Course ID", "Course name", "Instructor", "Credits", "Capacity", "Enrolled", "Available", "Status");
    private final JTable table = UiKit.table(model);
    private final JLabel countLabel = new JLabel(" ");

    public CataloguePanel(AppController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(UiKit.pageHeader("Course Catalogue", "Every course on offer, with live seat availability"), BorderLayout.NORTH);

        JPanel tools = UiKit.card(new FlowLayout(FlowLayout.LEFT, 14, 0));
        searchField.setPreferredSize(new Dimension(260, 36));
        searchField.setToolTipText("Search by course ID, name or instructor");
        sortBox.setPreferredSize(new Dimension(240, 36));
        openOnly.setOpaque(false);
        openOnly.setFont(Theme.plain(13));
        tools.add(UiKit.labelled("Search (ID, name, instructor)", searchField));
        tools.add(UiKit.labelled("Sort by", sortBox));
        JPanel chk = UiKit.transparent(new BorderLayout());
        chk.setBorder(new EmptyBorder(20, 0, 0, 0));
        chk.add(openOnly, BorderLayout.CENTER);
        tools.add(chk);

        searchField.getDocument().addDocumentListener(new SimpleDocListener(this::refresh));
        sortBox.addActionListener(e -> refresh());
        openOnly.addActionListener(e -> refresh());

        UiKit.setColumnRenderer(table, 7, new UiKit.StatusRenderer());
        UiKit.setColumnWidths(table, 80, 250, 170, 60, 70, 70, 70, 70);

        countLabel.setFont(Theme.plain(12));
        countLabel.setForeground(Theme.MUTED);

        JPanel center = UiKit.transparent(new BorderLayout(0, 12));
        center.add(tools, BorderLayout.NORTH);
        center.add(UiKit.scroll(table), BorderLayout.CENTER);
        center.add(countLabel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Comparator<Course> order = SORTERS.get(Math.max(0, sortBox.getSelectedIndex()));
        String key = searchField.getText().trim().toLowerCase();
        List<Course> all = controller.getCourses(order);
        List<Course> shown = new ArrayList<>();
        Iterator<Course> it = all.iterator();               // Iterator traversal
        while (it.hasNext()) {
            Course c = it.next();
            boolean matches = key.isEmpty() || c.getId().toLowerCase().contains(key)
                    || c.getName().toLowerCase().contains(key) || c.getInstructor().toLowerCase().contains(key);
            if (matches && (!openOnly.isSelected() || !c.isFull())) {
                shown.add(c);
            }
        }
        List<Object[]> rows = new ArrayList<>();
        for (Course c : shown) {
            rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCredits(), c.getCapacity(),
                    c.getEnrolled(), c.getAvailableSeats(), c.isFull() ? "Full" : "Open"});
        }
        UiKit.fill(model, rows);
        countLabel.setText("Showing " + shown.size() + " of " + all.size() + " courses");
    }

    /** Tiny helper so a lambda can listen to text changes. */
    static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable action;

        SimpleDocListener(Runnable action) { this.action = action; }

        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
    }
}
