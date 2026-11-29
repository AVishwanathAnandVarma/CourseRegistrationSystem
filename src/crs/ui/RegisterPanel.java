package crs.ui;

import crs.exception.AppException;
import crs.model.Course;
import crs.model.Person;
import crs.model.RegistrationRecord;
import crs.model.Student;
import crs.controller.AppController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Course registration page: pick a course (or type its ID) and register. */
public class RegisterPanel extends StudentContextPanel {
    private final DefaultTableModel model = UiKit.model(
            "Course ID", "Course name", "Instructor", "Credits", "Seats left", "Status");
    private final JTable table = UiKit.table(model);
    private final JTextField courseField = UiKit.field();
    private final JLabel summary = new JLabel(" ");

    public RegisterPanel(AppController controller, Person user) {
        super(controller, user, "Register for a Course", "Select a course below, or type its ID, then press Register");

        UiKit.setColumnRenderer(table, 5, new UiKit.StatusRenderer());
        UiKit.setColumnWidths(table, 80, 260, 170, 60, 70, 90);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = UiKit.selectedModelRow(table);
            if (!e.getValueIsAdjusting() && row >= 0) {
                courseField.setText(String.valueOf(model.getValueAt(row, 0)));
            }
        });

        courseField.setPreferredSize(new Dimension(150, 36));
        JButton register = UiKit.primary("Register");
        register.addActionListener(e -> doRegister());
        summary.setFont(Theme.bold(13));
        summary.setForeground(Theme.MUTED);

        JPanel actions = UiKit.card(new BorderLayout(16, 0));
        JPanel left = UiKit.transparent(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.add(UiKit.labelled("Course ID", courseField));
        JPanel btnWrap = UiKit.transparent(new BorderLayout());
        btnWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(19, 0, 0, 0));
        btnWrap.add(register, BorderLayout.CENTER);
        left.add(btnWrap);
        actions.add(left, BorderLayout.WEST);
        actions.add(summary, BorderLayout.EAST);

        JPanel body = UiKit.transparent(new BorderLayout(0, 12));
        body.add(UiKit.scroll(table), BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        setBody(body);
    }

    @Override
    protected void onStudentChanged() {
        Student s = getSelectedStudent();
        List<Object[]> rows = new ArrayList<>();
        for (Course c : controller.getCourses()) {
            String status = s != null && controller.isRegistered(s.getId(), c.getId()) ? "Registered"
                    : (c.isFull() ? "Full" : "Open");
            rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCredits(), c.getAvailableSeats(), status});
        }
        UiKit.fill(model, rows);
        if (s == null) {
            summary.setText("No student selected");
        } else {
            summary.setText(controller.getRegisteredCourses(s.getId()).size() + " course(s) registered  |  "
                    + controller.getTotalCredits(s.getId()) + " credits");
        }
    }

    private void doRegister() {
        Student s = getSelectedStudent();
        if (s == null) {
            UiKit.warn(this, "Please select a student first.");
            return;
        }
        try {
            RegistrationRecord rec = controller.register(s.getId(), courseField.getText());
            Course c = controller.findCourse(rec.getCourseId());
            UiKit.info(this, "Registration confirmed",
                    "Registration successful!\n\n"
                            + "Student:      " + s.getName() + " (ID " + s.getId() + ")\n"
                            + "Course:       " + c.getId() + " - " + c.getName() + "\n"
                            + "Instructor:   " + c.getInstructor() + "\n"
                            + "Credits:      " + c.getCredits() + "\n"
                            + "Seats left:   " + c.getAvailableSeats() + " of " + c.getCapacity() + "\n"
                            + "Total credits now: " + controller.getTotalCredits(s.getId()) + "\n"
                            + "Time:         " + rec.getFormattedTime());
            courseField.setText("");
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
        onStudentChanged();
    }
}
