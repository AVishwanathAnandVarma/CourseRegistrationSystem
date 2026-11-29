package crs.ui;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.model.Student;
import crs.service.StudentService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin page: add, update, delete, search students. IDs are generated automatically. */
public class StudentManagementPanel extends JPanel implements Refreshable {
    private static final String[] SEMESTERS = {"1", "2", "3", "4", "5", "6", "7", "8"};

    private final AppController controller;
    private final JLabel idLabel = new JLabel("Auto-generated");
    private final JTextField nameField = UiKit.field();
    private final JTextField emailField = UiKit.field();
    private final JComboBox<String> deptBox = UiKit.combo(StudentService.DEPARTMENTS);
    private final JComboBox<String> semBox = UiKit.combo(SEMESTERS);
    private final JTextField phoneField = UiKit.field();
    private final JTextField passwordField = UiKit.field();
    private final JTextField searchField = UiKit.field();
    private final DefaultTableModel model = UiKit.model(
            "ID", "Name", "Email", "Department", "Sem", "Phone", "Courses", "Credits");
    private final JTable table = UiKit.table(model);
    private final JLabel modeLabel = new JLabel("Adding a new student");
    private Integer selectedId = null;
    private List<Student> showing = null;

    public StudentManagementPanel(AppController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(UiKit.pageHeader("Manage Students", "Add, edit, search and remove student records"), BorderLayout.NORTH);

        idLabel.setFont(Theme.bold(13));
        idLabel.setForeground(Theme.ACCENT);
        idLabel.setPreferredSize(new Dimension(120, 36));
        passwordField.setText("student123");

        JPanel row1 = UiKit.transparent(new GridLayout(1, 4, 12, 0));
        row1.add(UiKit.labelled("Student ID", idLabel));
        row1.add(UiKit.labelled("Full name", nameField));
        row1.add(UiKit.labelled("Email", emailField));
        row1.add(UiKit.labelled("Phone (10 digits)", phoneField));
        JPanel row2 = UiKit.transparent(new GridLayout(1, 4, 12, 0));
        row2.add(UiKit.labelled("Department", deptBox));
        row2.add(UiKit.labelled("Semester", semBox));
        row2.add(UiKit.labelled("Login password", passwordField));
        row2.add(UiKit.transparent(new BorderLayout()));
        JPanel fields = UiKit.transparent(new GridLayout(2, 1, 0, 10));
        fields.add(row1);
        fields.add(row2);

        JButton add = UiKit.primary("Add student");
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

        JButton search = UiKit.secondary("Search by ID");
        JButton showAll = UiKit.secondary("Show all");
        search.addActionListener(e -> doSearch());
        showAll.addActionListener(e -> {
            searchField.setText("");
            showing = null;
            refresh();
        });
        searchField.setPreferredSize(new Dimension(200, 36));
        JPanel searchRow = UiKit.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.add(searchField);
        searchRow.add(search);
        searchRow.add(showAll);

        UiKit.setColumnWidths(table, 60, 150, 210, 150, 55, 100, 70, 70);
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
        List<Student> list = showing != null ? showing : controller.getStudents();
        List<Object[]> rows = new ArrayList<>();
        for (Student s : list) {
            rows.add(new Object[]{s.getId(), s.getName(), s.getEmail(), s.getDepartment(), s.getSemester(),
                    s.getPhone(), controller.getRegisteredCourses(s.getId()).size(), controller.getTotalCredits(s.getId())});
        }
        UiKit.fill(model, rows);
    }

    private void loadSelectedIntoForm() {
        int row = UiKit.selectedModelRow(table);
        if (row < 0) {
            return;
        }
        try {
            Student s = controller.getStudent((Integer) model.getValueAt(row, 0));
            selectedId = s.getId();
            idLabel.setText(String.valueOf(s.getId()));
            nameField.setText(s.getName());
            emailField.setText(s.getEmail());
            deptBox.setSelectedItem(s.getDepartment());
            semBox.setSelectedItem(String.valueOf(s.getSemester()));
            phoneField.setText(s.getPhone());
            passwordField.setText(s.getPassword());
            modeLabel.setText("Editing student " + s.getId());
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }

    private void clearForm() {
        selectedId = null;
        idLabel.setText("Auto-generated");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        passwordField.setText("student123");
        deptBox.setSelectedIndex(0);
        semBox.setSelectedIndex(0);
        table.clearSelection();
        modeLabel.setText("Adding a new student");
    }

    private void doAdd() {
        try {
            Student s = controller.addStudent(nameField.getText(), emailField.getText(),
                    (String) deptBox.getSelectedItem(), (String) semBox.getSelectedItem(),
                    phoneField.getText(), passwordField.getText());
            UiKit.info(this, "Student added", "Student " + s.getName() + " was added with ID " + s.getId() + ".");
            clearForm();
            showing = null;
            refresh();
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }

    private void doUpdate() {
        if (selectedId == null) {
            UiKit.warn(this, "Select a student in the table first, change the fields, then press Update.");
            return;
        }
        try {
            controller.updateStudent(selectedId, nameField.getText(), emailField.getText(),
                    (String) deptBox.getSelectedItem(), (String) semBox.getSelectedItem(),
                    phoneField.getText(), passwordField.getText());
            UiKit.info(this, "Student updated", "Student " + selectedId + " was updated.");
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
            UiKit.warn(this, "Select a student in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int courses = (Integer) model.getValueAt(row, 6);
        String msg = "Delete student " + id + " - " + model.getValueAt(row, 1) + "?"
                + (courses > 0 ? "\nTheir " + courses + " registration(s) will be cancelled and seats freed." : "");
        if (!UiKit.confirm(this, msg)) {
            return;
        }
        try {
            controller.deleteStudent(id);
            clearForm();
            showing = null;
            refresh();
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }

    private void doSearch() {
        try {
            Student s = controller.findStudent(searchField.getText());
            showing = Collections.singletonList(s);
            refresh();
            table.setRowSelectionInterval(0, 0);
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }
}
