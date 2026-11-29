package crs.ui;

import crs.controller.AppController;
import crs.model.Person;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

/** The main application window: a frame that hosts the MainPanel. */
public class MainFrame extends JFrame {
    private final MainPanel panel;

    public MainFrame(AppController controller, Person user, Runnable afterLogout) {
        super("Course Registration System");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        panel = new MainPanel(controller, user, () -> {
            dispose();
            afterLogout.run();
        });
        setContentPane(panel);
        setMinimumSize(new Dimension(1050, 660));
        pack();
        setLocationRelativeTo(null);
    }

    public void navigate(String pageKey) { panel.navigate(pageKey); }
}
