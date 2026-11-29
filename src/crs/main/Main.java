package crs.main;

import crs.controller.AppController;
import crs.exception.AppException;
import crs.ui.LoginFrame;
import crs.ui.UiKit;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Program entry point: loads data, then shows the login window. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiKit.installLookAndFeel();
            try {
                AppController controller = new AppController(Paths.get("data"), true);
                new LoginFrame(controller).setVisible(true);
            } catch (AppException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
