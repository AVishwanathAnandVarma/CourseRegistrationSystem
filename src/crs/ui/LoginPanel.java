package crs.ui;

import crs.controller.AppController;
import crs.exception.AuthenticationException;
import crs.model.Person;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Login screen content: choose Student or Admin, enter credentials. */
public class LoginPanel extends JPanel {
    private final AppController controller;
    private final Consumer<Person> onSuccess;
    private final JButton loginButton = UiKit.primary("Sign in");
    private final UiKit.ChipToggle studentChip = new UiKit.ChipToggle("Student");
    private final UiKit.ChipToggle adminChip = new UiKit.ChipToggle("Admin");
    private final JLabel idLabel = new JLabel("Student ID");
    private final JTextField idField = UiKit.field();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");

    public LoginPanel(AppController controller, Consumer<Person> onSuccess) {
        super(new GridLayout(1, 2));
        this.controller = controller;
        this.onSuccess = onSuccess;
        setPreferredSize(new Dimension(940, 580));
        add(buildBrandPanel());
        add(buildFormPanel());
    }

    public JButton getLoginButton() { return loginButton; }

    private JPanel buildBrandPanel() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x4F46E5), getWidth(), getHeight(), new Color(0x1E1B4B)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(-80, getHeight() - 220, 320, 320);
                g2.fillOval(getWidth() - 140, -90, 260, 260);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(60, 48, 40, 40));

        JLabel logo = new JLabel("CRS");
        logo.setOpaque(true);
        logo.setBackground(new Color(255, 255, 255, 40));
        logo.setForeground(Color.WHITE);
        logo.setFont(Theme.bold(18));
        logo.setBorder(new EmptyBorder(8, 14, 8, 14));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>Course Registration<br>System</html>");
        title.setFont(Theme.bold(34));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tag = new JLabel("<html>Browse courses, register in seconds and keep<br>track of your credits - all in one place.</html>");
        tag.setFont(Theme.plain(15));
        tag.setForeground(new Color(0xC7D2FE));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(logo);
        p.add(Box.createVerticalStrut(28));
        p.add(title);
        p.add(Box.createVerticalStrut(16));
        p.add(tag);
        p.add(Box.createVerticalGlue());
        for (String f : new String[]{"Live seat availability", "Duplicate & capacity checks", "Automatic credit calculation"}) {
            JLabel l = new JLabel("\u2713  " + f);
            l.setFont(Theme.bold(13));
            l.setForeground(Color.WHITE);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
            p.add(Box.createVerticalStrut(8));
        }
        JLabel foot = new JLabel("Java Collection Framework PBL Project");
        foot.setFont(Theme.plain(12));
        foot.setForeground(new Color(0xA5B4FC));
        foot.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(Box.createVerticalStrut(14));
        p.add(foot);
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(56, 56, 40, 56));

        JLabel hello = new JLabel("Welcome back");
        hello.setFont(Theme.bold(28));
        hello.setForeground(Theme.TEXT);
        hello.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Sign in to continue");
        sub.setFont(Theme.plain(14));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup group = new ButtonGroup();
        group.add(studentChip);
        group.add(adminChip);
        studentChip.setSelected(true);
        studentChip.addActionListener(e -> switchRole(false));
        adminChip.addActionListener(e -> switchRole(true));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chips.setOpaque(false);
        chips.add(studentChip);
        chips.add(Box.createHorizontalStrut(8));
        chips.add(adminChip);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        idLabel.setFont(Theme.bold(12));
        idLabel.setForeground(Theme.MUTED);
        JPanel idBox = UiKit.transparent(new BorderLayout(0, 4));
        idBox.add(idLabel, BorderLayout.NORTH);
        idBox.add(idField, BorderLayout.CENTER);

        UiKit.styleInput(passwordField);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(4, 10, 4, 10)));
        JPanel pwBox = UiKit.labelled("Password", passwordField);

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        show.setFont(Theme.plain(12));
        show.setForeground(Theme.MUTED);
        char defaultEcho = passwordField.getEchoChar();
        show.addActionListener(e -> passwordField.setEchoChar(show.isSelected() ? (char) 0 : defaultEcho));

        JButton login = loginButton;
        login.setPreferredSize(new Dimension(100, 42));
        login.addActionListener(e -> doLogin());

        errorLabel.setFont(Theme.bold(12));
        errorLabel.setForeground(Theme.DANGER);

        JLabel hint = new JLabel("<html>Demo logins &nbsp;|&nbsp; Student: <b>1001</b> / <b>student123</b><br>Admin: <b>admin</b> / <b>admin123</b></html>");
        hint.setFont(Theme.plain(12));
        hint.setForeground(Theme.MUTED);

        for (JComponent c : new JComponent[]{idBox, pwBox, show, errorLabel, login, hint}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        idBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        pwBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        p.add(hello);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(26));
        p.add(chips);
        p.add(Box.createVerticalStrut(18));
        p.add(idBox);
        p.add(Box.createVerticalStrut(12));
        p.add(pwBox);
        p.add(Box.createVerticalStrut(6));
        p.add(show);
        p.add(Box.createVerticalStrut(10));
        p.add(errorLabel);
        p.add(Box.createVerticalStrut(8));
        p.add(login);
        p.add(Box.createVerticalGlue());
        p.add(hint);
        return p;
    }

    private void switchRole(boolean admin) {
        idLabel.setText(admin ? "Username" : "Student ID");
        idField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
        idField.requestFocusInWindow();
    }

    private void doLogin() {
        boolean admin = adminChip.isSelected();
        try {
            Person person = controller.login(admin, idField.getText(), new String(passwordField.getPassword()));
            onSuccess.accept(person);
        } catch (AuthenticationException ex) {
            errorLabel.setText(ex.getMessage());
            passwordField.setText("");
        }
    }
}
