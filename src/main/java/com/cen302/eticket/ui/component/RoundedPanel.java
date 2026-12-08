package com.cen302.eticket.ui.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class RoundedPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final int radius;
  private final Color background;
  private Color hoverBorderColor;
  private boolean hovered;

  public RoundedPanel(int radius, Color background) {
    this.radius = radius;
    this.background = background;
    setOpaque(false);
  }

  public void setHoverBorderColor(Color color) {
    hoverBorderColor = color;
  }

  public void setHovered(boolean hovered) {
    this.hovered = hovered;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(background);
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
    g2.setColor(hovered && hoverBorderColor != null ? hoverBorderColor : UiTheme.LINE);
    g2.setStroke(new BasicStroke(hovered ? 1.5f : 1f));
    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
    g2.dispose();
    super.paintComponent(graphics);
  }
}
