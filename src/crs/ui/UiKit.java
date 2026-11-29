package crs.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/** Small toolkit of styled Swing components: buttons, cards, tables and dialogs. */
public final class UiKit {
    private UiKit() { }

    public static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
        UIManager.put("defaultFont", Theme.plain(13));
        UIManager.put("OptionPane.messageFont", Theme.plain(14));
        UIManager.put("OptionPane.buttonFont", Theme.bold(12));
    }

    // ------------------------------------------------------------------ buttons
    public static JButton primary(String text) { return new ModernButton(text, Theme.ACCENT, Color.WHITE); }

    public static JButton danger(String text) { return new ModernButton(text, Theme.DANGER, Color.WHITE); }

    public static JButton success(String text) { return new ModernButton(text, Theme.SUCCESS, Color.WHITE); }

    public static JButton secondary(String text) { return new ModernButton(text, Theme.NEUTRAL_BTN, Theme.TEXT); }

    /** Rounded button that paints itself, so it looks the same on every look-and-feel. */
    public static class ModernButton extends JButton {
        private final Color base;
        private boolean hover;

        public ModernButton(String text, Color base, Color foreground) {
            super(text);
            this.base = base;
            setForeground(foreground);
            setFont(Theme.bold(13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override public void updateUI() { setUI(new BasicButtonUI()); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? new Color(0xCBD5E1) : (hover ? base.darker() : base);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Sidebar navigation button that can be marked as the active page. */
    public static class NavButton extends JButton {
        private boolean active;
        private boolean hover;

        public NavButton(String text) {
            super(text);
            setForeground(new Color(0xE0E7FF));
            setFont(Theme.bold(13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 18, 0, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(200, 42));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(0xC7D2FE));
            repaint();
        }

        @Override public void updateUI() { setUI(new BasicButtonUI()); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || hover) {
                g2.setColor(active ? Theme.ACCENT : Theme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Segmented-control style toggle (used for Student / Admin on the login page). */
    public static class ChipToggle extends JToggleButton {
        public ChipToggle(String text) {
            super(text);
            setFont(Theme.bold(13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 22, 8, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override public void updateUI() { setUI(new BasicToggleButtonUI()); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? Theme.ACCENT : Theme.NEUTRAL_BTN);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            setForeground(isSelected() ? Color.WHITE : Theme.MUTED);
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ panels
    /** White rounded card with a thin border. */
    public static class CardPanel extends JPanel {
        public CardPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JPanel card(LayoutManager layout) { return new CardPanel(layout); }

    /** A card with a bold section title above the given content. */
    public static JPanel section(String title, JComponent content) {
        JPanel p = card(new BorderLayout(0, 10));
        JLabel t = new JLabel(title);
        t.setFont(Theme.bold(15));
        t.setForeground(Theme.TEXT);
        p.add(t, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.bold(24));
        t.setForeground(Theme.TEXT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.plain(13));
        s.setForeground(Theme.MUTED);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(javax.swing.Box.createVerticalStrut(2));
        p.add(s);
        return p;
    }

    public static JPanel statCard(String title, String value, Color accent) {
        JPanel p = card(new BorderLayout(0, 4));
        JLabel t = new JLabel(title);
        t.setFont(Theme.bold(12));
        t.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.bold(28));
        v.setForeground(accent);
        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JPanel buttonRow(JComponent... buttons) {
        JPanel p = transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        for (JComponent b : buttons) {
            p.add(b);
        }
        return p;
    }

    // ------------------------------------------------------------------ inputs
    public static JTextField field() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    public static void styleInput(JComponent c) {
        c.setFont(Theme.plain(13));
        c.setPreferredSize(new Dimension(120, 36));
        if (c instanceof JTextField) {
            c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER, 1, true), new EmptyBorder(4, 10, 4, 10)));
        }
    }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setFont(Theme.plain(13));
        c.setPreferredSize(new Dimension(120, 36));
        return c;
    }

    /** Small grey label above an input component. */
    public static JPanel labelled(String label, JComponent input) {
        JPanel p = transparent(new BorderLayout(0, 4));
        JLabel l = new JLabel(label);
        l.setFont(Theme.bold(12));
        l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    // ------------------------------------------------------------------ tables
    /** Read-only table model whose column classes follow the data (so numbers sort numerically). */
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int c) {
                if (getRowCount() > 0 && getValueAt(0, c) != null) {
                    return getValueAt(0, c).getClass();
                }
                return Object.class;
            }
        };
    }

    public static void fill(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) {
            model.addRow(r);
        }
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(34);
        t.setFont(Theme.plain(13));
        t.setForeground(Theme.TEXT);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(Theme.SELECT);
        t.setSelectionForeground(Theme.TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);   // columns shrink/grow proportionally
        t.setDefaultRenderer(Object.class, new ZebraRenderer());
        t.setDefaultRenderer(Integer.class, new ZebraRenderer());
        t.setDefaultRenderer(String.class, new ZebraRenderer());
        JTableHeader h = t.getTableHeader();
        h.setDefaultRenderer(new HeaderRenderer());
        h.setPreferredSize(new Dimension(0, 38));
        h.setReorderingAllowed(false);
        return t;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setColumnHeaderView(table.getTableHeader());   // always show the column headers
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Applies a renderer to one column by header name. */
    public static void setColumnRenderer(JTable table, int column, TableCellRenderer renderer) {
        table.getColumnModel().getColumn(column).setCellRenderer(renderer);
    }

    /**
     * Sets column widths. Narrow columns (IDs, numbers, status) keep at least their given width,
     * wide columns (names, emails) are the ones that shrink or grow with the window.
     */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            javax.swing.table.TableColumn col = table.getColumnModel().getColumn(i);
            col.setPreferredWidth(widths[i]);
            col.setWidth(widths[i]);
            if (widths[i] <= 120) {
                col.setMinWidth(widths[i]);
            }
        }
    }

    /** Converts the selected view row into the model row (needed because tables are sortable). */
    public static int selectedModelRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    public static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setBackground(new Color(0xEEF2FF));
            setForeground(Theme.TEXT);
            setFont(Theme.bold(12));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 10, 0, 10)));
            setHorizontalAlignment(v != null && c > 0 && isNumericColumn(t, c) ? CENTER : LEFT);
            return this;
        }

        private boolean isNumericColumn(JTable t, int c) {
            return Number.class.isAssignableFrom(t.getColumnClass(c));
        }
    }

    /** Alternating row colours, padded cells, numbers centred. */
    public static class ZebraRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setForeground(Theme.TEXT);
            setBackground(sel ? Theme.SELECT : (r % 2 == 0 ? Color.WHITE : Theme.ROW_ALT));
            setHorizontalAlignment(v instanceof Number ? CENTER : LEFT);
            return this;
        }
    }

    /** Colours status words: Full/DROPPED red, Open/REGISTERED green, Registered blue. */
    public static class StatusRenderer extends ZebraRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = v == null ? "" : v.toString();
            setFont(Theme.bold(12));
            switch (s) {
                case "Full": case "DROPPED": setForeground(Theme.DANGER); break;
                case "Open": case "REGISTERED": setForeground(Theme.SUCCESS); break;
                case "Registered": setForeground(Theme.ACCENT); break;
                default: setForeground(Theme.TEXT);
            }
            return this;
        }
    }

    /** Draws a percentage as a coloured progress bar inside a table cell. */
    public static class BarRenderer extends JPanel implements TableCellRenderer {
        private int percent;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            percent = v instanceof Number ? ((Number) v).intValue() : 0;
            setBackground(sel ? Theme.SELECT : (r % 2 == 0 ? Color.WHITE : Theme.ROW_ALT));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int labelW = 40;
            int x = 10;
            int w = Math.max(10, getWidth() - x - labelW - 8);
            int h = 10;
            int y = (getHeight() - h) / 2;
            g2.setColor(new Color(0xE2E8F0));
            g2.fillRoundRect(x, y, w, h, h, h);
            Color fill = percent >= 100 ? Theme.DANGER : (percent >= 75 ? Theme.WARNING : Theme.SUCCESS);
            g2.setColor(fill);
            g2.fillRoundRect(x, y, Math.max(h, w * Math.min(percent, 100) / 100), h, h, h);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.bold(12));
            g2.drawString(percent + "%", x + w + 8, y + h);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ dialogs
    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Action not completed", JOptionPane.ERROR_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
