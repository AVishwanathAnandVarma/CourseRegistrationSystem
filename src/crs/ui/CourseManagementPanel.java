package crs.ui;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.model.Course;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin page: add, update, delete and search courses. */
public class CourseManagementPanel extends JPanel implements Refreshable {
    private final AppController controller;
    private final JTextField idField = UiKit.field();
    private final JTextField nameField = UiKit.field();
    private final JTextField instructorField = UiKit.field();
    private final JTextField creditsField = UiKit.field();
    private final JTextField capacityField = UiKit.field();
    private final JTextField searchField = UiKit.field();
    private final DefaultTableModel model = UiKit.model(
            "Course ID", "Course name", "Instructor", "Credits", "Capacity", "Enrolled", "Available", "Status");
    private final JTable table = UiKit.table(model);
    private final JLabel modeLabel = new JLabel("Adding a new course");
    private List<Course> showing = null;      // null = show all, otherwise a search result

    public CourseManagementPanel(AppController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(UiKit.pageHeader("Manage Courses", "Create, edit and remove courses; set instructors, credits and capacity"), BorderLayout.NORTH);

        // ---- form card
        JPanel fields = UiKit.transparent(new GridLayout(1, 5, 12, 0));
        fields.add(UiKit.labelled("Course ID (e.g. CS401)", idField));
        fields.add(UiKit.labelled("Course name", nameField));
        fields.add(UiKit.labelled("Instructor", instructorField));
        fields.add(UiKit.labelled("Credits (1-6)", creditsField));
        fields.add(UiKit.labelled("Capacity (1-500)", capacityField));

        JButton add = UiKit.primary("Add course");
        JButton update = UiKit.success("Update selected");
        JButton delete = UiKit.danger("Delete selected");
        JButton clear = UiKit.secondary("Clear form");
        add.addActionListener(e -> doAdd());
        update.addActionListener(e -> doUpdate());
        delete.addActionListener(e -> doDelete());
        clear.addActionListener(e -> clearForm());

        modeLabel.setFont(Theme.bold(12));
        modeLabel.setForeground(Theme.MUTED);
        JPanel btnRow = UiKit.transparent(new BorderLayout());
        btnRow.add(UiKit.buttonRow(add, update, delete, clear), BorderLayout.WEST);
        btnRow.add(modeLabel, BorderLayout.EAST);

        JPanel form = UiKit.card(new BorderLayout(0, 14));
        form.add(fields, BorderLayout.CENTER);
        form.add(btnRow, BorderLayout.SOUTH);

        // ---- search card
        JButton search = UiKit.secondary("Search by ID");
        JButton showAll = UiKit.secondary("Show all");
        search.addActionListener(e -> doSearch());
        showAll.addActionListener(e -> {
            searchField.setText("");
            showing = null;
            refresh();
        });
        JPanel searchRow = UiKit.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchField.setPreferredSize(new java.awt.Dimension(200, 36));
        searchRow.add(searchField);
        searchRow.add(search);
        searchRow.add(showAll);

        UiKit.setColumnRenderer(table, 7, new UiKit.StatusRenderer());
        UiKit.setColumnWidths(table, 80, 240, 170, 60, 70, 70, 70, 70);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedIntoForm();
            }
        });

        JPanel tableCard = UiKit.card(new BorderLayout(0, 10));
        tableCard.add(searchRow, BorderLayout.NORTH);
        tableCard.add(UiKit.scroll(table), BorderLayout.CENTER);

        JPanel center = UiKit.transparent(new BorderLayout(0, 14));
        center.add(form, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        List<Course> list = showing != null ? showing : controller.getCourses();
        List<Object[]> rows = new ArrayList<>();
        for (Course c : list) {
            // re-read from the controller so numbers are always current
            rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCredits(), c.getCapacity(),
                    c.getEnrolled(), c.getAvailableSeats(), c.isFull() ? "Full" : "Open"});
        }
        UiKit.fill(model, rows);
    }

    private void loadSelectedIntoForm() {
        int row = UiKit.selectedModelRow(table);
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        instructorField.setText(String.valueOf(model.getValueAt(row, 2)));
        creditsField.setText(String.valueOf(model.getValueAt(row, 3)));
        capacityField.setText(String.valueOf(model.getValueAt(row, 4)));
        idField.setEditable(false);
        modeLabel.setText("Editing " + idField.getText() + "  (Course ID cannot be changed)");
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{idField, nameField, instructorField, creditsField, capacityField}) {
            f.setText("");
        }
        idField.setEditable(true);
        table.clearSelection();
        modeLabel.setText("Adding a new course");
    }

    private void doAdd() {
        try {
            Course c = controller.addCourse(idField.getText(), nameField.getText(), instructorField.getText(),
                    creditsField.getText(), capacityField.getText());
            UiKit.info(this, "Course added", "Course " + c.getId() + " - " + c.getName() + " was added.");
            clearForm();
            showing = null;
            refresh();
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }

    private void doUpdate() {
        if (UiKit.selectedModelRow(table) < 0 || idField.isEditable()) {
            UiKit.warn(this, "Select a course in the table first, change the fields, then press Update.");
            return;
        }
        try {
            controller.updateCourse(idField.getText(), nameField.getText(), instructorField.getText(),
                    creditsField.getText(), capacityField.getText());
            UiKit.info(this, "Course updated", "Course " + idField.getText() + " was updated.");
            clearForm();
            showing = null;
            refresh();
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }

    private void doDelete() {
        int row = UiKit.selectedModelRow(table);
        if (row < 0) {
            UiKit.warn(this, "Select a course in the table first.");
            return;
        }
        String id = String.valueOf(model.getValueAt(row, 0));
        int enrolled = (Integer) model.getValueAt(row, 5);
        String msg = "Delete course " + id + "?" + (enrolled > 0
                ? "\n" + enrolled + " student(s) are registered and will be removed from it." : "");
        if (!UiKit.confirm(this, msg)) {
            return;
        }
        try {
            controller.deleteCourse(id);
            clearForm();
            showing = null;
            refresh();
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }

    private void doSearch() {
        try {
            Course c = controller.findCourse(searchField.getText());
            showing = Collections.singletonList(c);
            refresh();
            table.setRowSelectionInterval(0, 0);
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }
}
