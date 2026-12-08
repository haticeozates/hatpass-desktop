package com.cen302.eticket.ui.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

public class ModernButton extends JButton {
  private static final long serialVersionUID = 1L;

  private Color backgroundColor;
  private final boolean outlined;
  private boolean hover;
  private boolean pressed;

  public ModernButton(String text, Color background, Color foreground, boolean outlined) {
    super(plainButtonText(text));
    backgroundColor = background;
    this.outlined = outlined;
    setFont(UiTheme.font(13, java.awt.Font.BOLD));
    setForeground(foreground);
    setFocusPainted(false);
    setBorder(new EmptyBorder(10, 14, 10, 14));
    setContentAreaFilled(false);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addMouseListener(
        new java.awt.event.MouseAdapter() {
          @Override
          public void mouseEntered(java.awt.event.MouseEvent event) {
            hover = true;
            repaint();
          }

          @Override
          public void mouseExited(java.awt.event.MouseEvent event) {
            hover = false;
            repaint();
          }

          @Override
          public void mousePressed(java.awt.event.MouseEvent event) {
            pressed = true;
            repaint();
          }

          @Override
          public void mouseReleased(java.awt.event.MouseEvent event) {
            pressed = false;
            repaint();
          }
        });
  }

  @Override
  public void setBackground(Color background) {
    super.setBackground(background);
    if (background != null) {
      backgroundColor = background;
      repaint();
    }
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(
        java.awt.RenderingHints.KEY_ANTIALIASING,
        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
    Color drawColor = isEnabled() ? backgroundColor : new Color(47, 57, 74);
    if (pressed && isEnabled()) {
      drawColor = backgroundColor.darker();
    } else if (hover && isEnabled()) {
      drawColor = brightenColor(backgroundColor, 0.15f);
    }
    g2.setColor(drawColor);
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
    g2.setStroke(new BasicStroke(1.2f));
    g2.setColor(outlined ? (hover && isEnabled() ? UiTheme.BLUE : UiTheme.LINE) : highlightColor());
    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
    g2.dispose();

    Graphics2D textGraphics = (Graphics2D) graphics.create();
    UiTheme.applyTextRenderingHints(textGraphics);
    super.paintComponent(textGraphics);
    textGraphics.dispose();
  }

  private Color highlightColor() {
    return hover && isEnabled() ? new Color(255, 255, 255, 45) : new Color(255, 255, 255, 0);
  }

  private static Color brightenColor(Color color, float factor) {
    int red = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * factor));
    int green = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * factor));
    int blue = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * factor));
    return new Color(red, green, blue, color.getAlpha());
  }

  private static String plainButtonText(String text) {
    int index = 0;
    while (index < text.length()) {
      int codePoint = text.codePointAt(index);
      if (Character.isLetterOrDigit(codePoint)) {
        break;
      }
      index += Character.charCount(codePoint);
    }
    return text.substring(index).trim();
  }
}
