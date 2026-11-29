package crs.ui;

import crs.controller.AppController;
import crs.model.Admin;
import crs.model.Person;
import crs.model.Student;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * INHERITANCE: base class for pages that work on "one student" (Register, My Courses).
 * - A student logged in sees only themselves (selector locked).
 * - An administrator can pick any student from the drop-down.
 * Subclasses just implement onStudentChanged() to show data for getSelectedStudent().
 */
public abstract class StudentContextPanel extends JPanel implements Refreshable {
    protected final AppController controller;
    protected final Person user;
    private final JComboBox<Student> studentCombo = new JComboBox<>();
    private boolean updating;

    protected StudentContextPanel(AppController controller, Person user, String title, String subtitle) {
        this.controller = controller;
        this.user = user;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = UiKit.transparent(new BorderLayout());
        header.add(UiKit.pageHeader(title, subtitle), BorderLayout.WEST);

        JPanel selector = UiKit.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JLabel l = new JLabel(user instanceof Admin ? "Student:" : "Signed in as:");
        l.setFont(Theme.bold(13));
        l.setForeground(Theme.MUTED);
        studentCombo.setFont(Theme.plain(13));
        studentCombo.setPreferredSize(new Dimension(250, 36));
        studentCombo.setEnabled(user instanceof Admin);
        studentCombo.addActionListener(e -> {
            if (!updating) {
                onStudentChanged();
            }
        });
        selector.add(l);
        selector.add(studentCombo);
        header.add(selector, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    protected void setBody(JComponent body) { add(body, BorderLayout.CENTER); }

    /** The student the page is currently working on, or null when there are no students. */
    protected Student getSelectedStudent() { return (Student) studentCombo.getSelectedItem(); }

    protected abstract void onStudentChanged();

    @Override
    public final void refresh() {
        updating = true;
        Student previous = getSelectedStudent();
        studentCombo.removeAllItems();
        if (user instanceof Admin) {
            for (Student s : controller.getStudents()) {
                studentCombo.addItem(s);
            }
            if (previous != null) {
                for (int i = 0; i < studentCombo.getItemCount(); i++) {
                    if (studentCombo.getItemAt(i).getId() == previous.getId()) {
                        studentCombo.setSelectedIndex(i);
                    }
                }
            }
        } else {
            try {
                studentCombo.addItem(controller.getStudent(user.getId()));
            } catch (crs.exception.AppException ignored) {
                // student removed while logged in - combo stays empty
            }
        }
        updating = false;
        onStudentChanged();
    }
}
