package crs.ui;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.model.Course;
import crs.model.Person;
import crs.model.RegistrationRecord;
import crs.model.Student;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Registered courses (with Drop button, total credits) and the registration history. */
public class MyCoursesPanel extends StudentContextPanel {
    private final DefaultTableModel courseModel = UiKit.model("Course ID", "Course name", "Instructor", "Credits");
    private final JTable courseTable = UiKit.table(courseModel);
    private final DefaultTableModel historyModel = UiKit.model("Date & time", "Course ID", "Course name", "Action");
    private final JTable historyTable = UiKit.table(historyModel);
    private final JLabel creditsLabel = new JLabel(" ");

    public MyCoursesPanel(AppController controller, Person user) {
        super(controller, user, user instanceof crs.model.Admin ? "Student Registrations" : "My Registered Courses",
                "Your enrolled courses, total credits and full registration history");

        UiKit.setColumnWidths(courseTable, 90, 300, 200, 70);
        UiKit.setColumnRenderer(historyTable, 3, new UiKit.StatusRenderer());
        UiKit.setColumnWidths(historyTable, 190, 90, 300, 110);

        JButton drop = UiKit.danger("Drop selected course");
        drop.addActionListener(e -> doDrop());
        creditsLabel.setFont(Theme.bold(15));
        creditsLabel.setForeground(Theme.ACCENT);

        JPanel bottom = UiKit.card(new BorderLayout());
        bottom.add(creditsLabel, BorderLayout.WEST);
        bottom.add(drop, BorderLayout.EAST);

        JPanel coursesTab = UiKit.transparent(new BorderLayout(0, 12));
        coursesTab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        coursesTab.add(UiKit.scroll(courseTable), BorderLayout.CENTER);
        coursesTab.add(bottom, BorderLayout.SOUTH);

        JPanel historyTab = UiKit.transparent(new BorderLayout());
        historyTab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        historyTab.add(UiKit.scroll(historyTable), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.bold(13));
        tabs.addTab("Registered courses", coursesTab);
        tabs.addTab("Registration history", historyTab);
        setBody(tabs);
    }

    @Override
    protected void onStudentChanged() {
        Student s = getSelectedStudent();
        List<Object[]> rows = new ArrayList<>();
        List<Object[]> history = new ArrayList<>();
        if (s != null) {
            for (Course c : controller.getRegisteredCourses(s.getId())) {
                rows.add(new Object[]{c.getId(), c.getName(), c.getInstructor(), c.getCredits()});
            }
            for (RegistrationRecord r : controller.getHistory(s.getId())) {
                String name;
                try {
                    name = controller.findCourse(r.getCourseId()).getName();
                } catch (AppException e) {
                    name = "(course removed)";
                }
                history.add(new Object[]{r.getFormattedTime(), r.getCourseId(), name, r.getAction().name()});
            }
            creditsLabel.setText("Total registered credits: " + controller.getTotalCredits(s.getId())
                    + "   (" + rows.size() + " courses)");
        } else {
            creditsLabel.setText("No student selected");
        }
        UiKit.fill(courseModel, rows);
        UiKit.fill(historyModel, history);
    }

    private void doDrop() {
        Student s = getSelectedStudent();
        int row = UiKit.selectedModelRow(courseTable);
        if (s == null || row < 0) {
            UiKit.warn(this, "Please select a course in the table first.");
            return;
        }
        String id = String.valueOf(courseModel.getValueAt(row, 0));
        String name = String.valueOf(courseModel.getValueAt(row, 1));
        if (!UiKit.confirm(this, "Drop " + id + " - " + name + "?\nThe seat will become available to other students.")) {
            return;
        }
        try {
            controller.drop(s.getId(), id);
            UiKit.info(this, "Course dropped", id + " - " + name + " was dropped successfully.");
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
        onStudentChanged();
    }
}
