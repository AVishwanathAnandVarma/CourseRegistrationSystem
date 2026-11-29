package crs.ui;

import crs.controller.AppController;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

/** The login window: a frame that simply hosts the LoginPanel. */
public class LoginFrame extends JFrame {
    public LoginFrame(AppController controller) {
        super("Course Registration System - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        LoginPanel panel = new LoginPanel(controller, person -> {
            new MainFrame(controller, person, () -> new LoginFrame(controller).setVisible(true)).setVisible(true);
            dispose();
        });
        setContentPane(panel);
        getRootPane().setDefaultButton(panel.getLoginButton());   // Enter key = Sign in
        setMinimumSize(new Dimension(860, 540));
        pack();
        setLocationRelativeTo(null);
    }
}
