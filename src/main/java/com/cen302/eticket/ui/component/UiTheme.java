package com.cen302.eticket.ui.component;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;

public final class UiTheme {
  public static final Color INK = new Color(249, 250, 251);
  public static final Color MUTED = new Color(156, 163, 175);
  public static final Color PAGE = new Color(11, 15, 25);
  public static final Color CARD = new Color(17, 24, 39);
  public static final Color CARD_ALT = new Color(20, 31, 49);
  public static final Color TABLE_ROW = new Color(15, 23, 42);
  public static final Color TABLE_ALT_ROW = new Color(9, 14, 24);
  public static final Color FIELD = new Color(10, 15, 25);
  public static final Color LINE = new Color(31, 41, 55);
  public static final Color STATUS_WARNING_BG = new Color(61, 45, 18);
  public static final Color STATUS_DANGER_BG = new Color(63, 30, 38);
  public static final Color STATUS_MUTED_BG = new Color(39, 47, 63);
  public static final Color BLUE = new Color(59, 130, 246);
  public static final Color BLUE_DARK = new Color(37, 99, 235);
  public static final Color GREEN = new Color(16, 185, 129);
  public static final Color RED = new Color(239, 68, 68);
  public static final Color AMBER = new Color(245, 158, 11);
  public static final Color SIDEBAR = new Color(10, 16, 32);
  public static final Color NAV_ACTIVE = new Color(30, 41, 66);
  public static final Color INK_SOFT = new Color(209, 213, 219);
  public static final Color STATUS_POSITIVE_BG = new Color(18, 53, 49);
  public static final Color NOTE_BG = new Color(23, 33, 56);
  public static final String FONT_FAMILY = resolveFontFamily();

  private UiTheme() {}

  public static void applyTextRenderingHints(Graphics2D graphics) {
    graphics.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    graphics.setRenderingHint(
        RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
  }

  public static Font font(int size, int style) {
    return new Font(FONT_FAMILY, style, size);
  }

  public static Color categoryAccent(String category) {
    if (category.equals("Concert") || category.equals("Konser")) {
      return new Color(56, 189, 248);
    }
    if (category.equals("Theater") || category.equals("Tiyatro")) {
      return new Color(167, 139, 250);
    }
    if (category.equals("Conference") || category.equals("Konferans")) {
      return new Color(45, 212, 191);
    }
    if (category.equals("Festival")) {
      return new Color(251, 113, 133);
    }
    if (category.equals("Workshop") || category.equals("Atölye")) {
      return new Color(34, 197, 94);
    }
    if (category.equals("Sports") || category.equals("Spor")) {
      return new Color(251, 191, 36);
    }
    return MUTED;
  }

  private static String resolveFontFamily() {
    String[] preferredFonts = {"Arial", "Helvetica Neue", "SansSerif", Font.SANS_SERIF};
    String[] availableFonts =
        GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
    for (String preferred : preferredFonts) {
      for (String available : availableFonts) {
        if (available.equalsIgnoreCase(preferred)) {
          return available;
        }
      }
    }
    return Font.SANS_SERIF;
  }
}
