package crs.test;

import crs.controller.AppController;
import crs.model.Person;
import crs.ui.LoginPanel;
import crs.ui.MainPanel;
import crs.ui.UiKit;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/**
 * Smoke-tests the GUI (every page is built and refreshed) and saves PNG screenshots.
 * Needs a display:  xvfb-run -a java -cp out crs.test.ScreenshotGenerator docs/screenshots
 */
public class ScreenshotGenerator {
    public static void main(String[] args) throws Exception {
        File outDir = new File(args.length > 0 ? args[0] : "docs/screenshots");
        outDir.mkdirs();
        Path data = Files.createTempDirectory("crs-shots");
        SwingUtilities.invokeAndWait(UiKit::installLookAndFeel);
        AppController controller = new AppController(data, true);

        // ---- login screen
        final LoginPanel[] login = new LoginPanel[1];
        SwingUtilities.invokeAndWait(() -> login[0] = new LoginPanel(controller, p -> { }));
        shot(login[0], new File(outDir, "01_login.png"));

        // ---- student session (as Aarav, ID 1001)
        Person student = controller.login(false, "1001", "student123");
        MainPanel sp = open(controller, student);
        String[][] studentPages = {{"dashboard", "02_student_dashboard"}, {"catalogue", "03_course_catalogue"},
                {"register", "04_register_course"}, {"mycourses", "05_my_registered_courses"}};
        for (String[] p : studentPages) {
            show(sp, p[0]);
            shot(sp, new File(outDir, p[1] + ".png"));
        }

        // ---- admin session
        Person admin = controller.login(true, "admin", "admin123");
        MainPanel ap = open(controller, admin);
        String[][] adminPages = {{"dashboard", "06_admin_dashboard"}, {"manageCourses", "07_manage_courses"},
                {"manageStudents", "08_manage_students"}, {"reports", "09_reports"}, {"mycourses", "10_admin_registrations"}};
        for (String[] p : adminPages) {
            show(ap, p[0]);
            shot(ap, new File(outDir, p[1] + ".png"));
        }
        System.out.println("GUI smoke test OK - screenshots saved to " + outDir.getAbsolutePath());
        System.exit(0);
    }

    private static MainPanel open(AppController c, Person p) throws Exception {
        final MainPanel[] holder = new MainPanel[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new MainPanel(c, p, () -> { }));
        return holder[0];
    }

    private static void show(MainPanel panel, String page) throws Exception {
        SwingUtilities.invokeAndWait(() -> panel.navigate(page));
    }

    /** Lays the component out at its preferred size and writes it to a PNG (works without a screen). */
    private static void shot(JComponent c, File file) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Dimension d = c.getPreferredSize();
                c.setSize(d);
                layoutAll(c);
                layoutAll(c);
                BufferedImage img = new BufferedImage(d.width, d.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = img.createGraphics();
                c.printAll(g);
                g.dispose();
                ImageIO.write(img, "png", file);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static void layoutAll(Component c) {
        if (c instanceof Container) {
            Container ct = (Container) c;
            ct.doLayout();
            for (Component child : ct.getComponents()) {
                layoutAll(child);
            }
        }
    }
}
