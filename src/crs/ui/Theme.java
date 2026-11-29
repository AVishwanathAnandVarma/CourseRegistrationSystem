package crs.ui;

import java.awt.Color;
import java.awt.Font;

/** One place for the colour palette and fonts so every screen looks consistent. */
public final class Theme {
    private Theme() { }

    public static final Color SIDEBAR = new Color(0x1E1B4B);
    public static final Color SIDEBAR_HOVER = new Color(0x312E81);
    public static final Color ACCENT = new Color(0x4F46E5);
    public static final Color ACCENT_DARK = new Color(0x3730A3);
    public static final Color BG = new Color(0xF1F5F9);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color ROW_ALT = new Color(0xF8FAFC);
    public static final Color SELECT = new Color(0xE0E7FF);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color NEUTRAL_BTN = new Color(0xE2E8F0);

    private static final String FAMILY = pickFamily();

    /** Uses the first modern font found on this computer, otherwise the Java default. */
    private static String pickFamily() {
        java.util.Set<String> installed = new java.util.HashSet<>(java.util.Arrays.asList(
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto", "Open Sans", "Ubuntu"}) {
            if (installed.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font plain(int size) { return new Font(FAMILY, Font.PLAIN, size); }

    public static Font bold(int size) { return new Font(FAMILY, Font.BOLD, size); }
}
