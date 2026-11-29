package crs.ui;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.service.ReportService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Reports: totals, course-wise enrolment, full courses, student-wise registrations + export. */
public class ReportsPanel extends JPanel implements Refreshable {
    private final AppController controller;
    private final JPanel statsRow = UiKit.transparent(new GridLayout(1, 5, 14, 0));
    private final DefaultTableModel courseModel = UiKit.model(
            "Course ID", "Course name", "Instructor", "Capacity", "Enrolled", "Available", "Occupancy");
    private final DefaultTableModel fullModel = UiKit.model("Course ID", "Course name", "Instructor", "Capacity", "Enrolled");
    private final DefaultTableModel studentModel = UiKit.model(
            "Student ID", "Name", "Department", "Courses", "Credits", "Registered course IDs");

    public ReportsPanel(AppController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = UiKit.transparent(new BorderLayout());
        header.add(UiKit.pageHeader("Reports", "Enrolment statistics across the whole college"), BorderLayout.WEST);
        JButton export = UiKit.primary("Export report (.txt)");
        export.addActionListener(e -> doExport());
        header.add(export, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable courseTable = UiKit.table(courseModel);
        UiKit.setColumnRenderer(courseTable, 6, new UiKit.BarRenderer());
        UiKit.setColumnWidths(courseTable, 80, 240, 170, 70, 70, 70, 190);
        JTable fullTable = UiKit.table(fullModel);
        UiKit.setColumnWidths(fullTable, 80, 260, 180, 80, 80);
        JTable studentTable = UiKit.table(studentModel);
        UiKit.setColumnWidths(studentTable, 80, 170, 170, 70, 70, 260);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.bold(13));
        tabs.addTab("Course-wise enrollment", pad(UiKit.scroll(courseTable)));
        tabs.addTab("Fully occupied courses", pad(UiKit.scroll(fullTable)));
        tabs.addTab("Student-wise registrations", pad(UiKit.scroll(studentTable)));

        JPanel center = UiKit.transparent(new BorderLayout(0, 16));
        center.add(statsRow, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private static JPanel pad(java.awt.Component c) {
        JPanel p = UiKit.transparent(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 0, 0, 0));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        ReportService rs = controller.reports();
        statsRow.removeAll();
        statsRow.add(UiKit.statCard("TOTAL STUDENTS", String.valueOf(rs.totalStudents()), Theme.ACCENT));
        statsRow.add(UiKit.statCard("TOTAL COURSES", String.valueOf(rs.totalCourses()), new Color(0x0891B2)));
        statsRow.add(UiKit.statCard("TOTAL ENROLMENTS", String.valueOf(rs.totalEnrollments()), Theme.SUCCESS));
        statsRow.add(UiKit.statCard("FULL COURSES", String.valueOf(rs.fullCourses().size()), Theme.DANGER));
        statsRow.add(UiKit.statCard("AVAILABLE SEATS", String.valueOf(rs.totalAvailableSeats()), Theme.WARNING));
        statsRow.revalidate();
        statsRow.repaint();

        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        for (Object[] r : rs.courseWiseRows()) {
            rows.add(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5], r[6]});
        }
        UiKit.fill(courseModel, rows);
        UiKit.fill(fullModel, rs.fullCourseRows());
        UiKit.fill(studentModel, rs.studentWiseRows());
    }

    private void doExport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("course_registration_report.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            controller.exportReport(chooser.getSelectedFile().toPath());
            UiKit.info(this, "Report saved", "Report saved to:\n" + chooser.getSelectedFile().getAbsolutePath());
        } catch (AppException ex) {
            UiKit.error(this, ex.getMessage());
        }
    }
}
