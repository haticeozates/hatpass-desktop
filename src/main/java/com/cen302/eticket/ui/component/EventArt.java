package com.cen302.eticket.ui.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import javax.swing.JPanel;

/**
 * Concert-stage illustration drawn entirely in code (no image files): night sky, stage
 * lights, a crowd and a ticket stub. Children added to the panel are drawn on top.
 */
public class EventArt extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final Color SKY_TOP = new Color(9, 14, 30);
  private static final Color SKY_BOTTOM = new Color(33, 27, 72);
  private static final Color CROWD = new Color(6, 9, 20);
  private static final Color[] BEAMS = {
    new Color(59, 130, 246), new Color(167, 139, 250), new Color(45, 212, 191)
  };

  /** Creates the illustration panel. */
  public EventArt() {
    setOpaque(true);
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int width = getWidth();
    int height = getHeight();
    g2.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, height, SKY_BOTTOM));
    g2.fillRect(0, 0, width, height);
    paintStars(g2, width, height);
    int stageY = (int) (height * 0.70);
    paintBeams(g2, width, stageY);
    paintStage(g2, width, stageY);
    paintTicket(g2, width, height);
    paintCrowd(g2, width, height, stageY);
    g2.dispose();
  }

  private static void paintStars(Graphics2D g2, int width, int height) {
    Random random = new Random(7);
    for (int i = 0; i < 90; i++) {
      int x = random.nextInt(Math.max(1, width));
      int y = random.nextInt(Math.max(1, height / 2));
      int alpha = 40 + random.nextInt(120);
      g2.setColor(new Color(255, 255, 255, alpha));
      int size = random.nextInt(3) == 0 ? 2 : 1;
      g2.fillOval(x, y, size, size);
    }
  }

  private static void paintBeams(Graphics2D g2, int width, int stageY) {
    int[] sources = {width / 5, width / 2, width * 4 / 5};
    int[] targets = {-width / 6, width / 3, width + width / 6};
    for (int i = 0; i < sources.length; i++) {
      Color beam = BEAMS[i % BEAMS.length];
      Polygon polygon = new Polygon();
      polygon.addPoint(sources[i] - 6, stageY - 40);
      polygon.addPoint(sources[i] + 6, stageY - 40);
      polygon.addPoint(targets[i] + width / 7, 0);
      polygon.addPoint(targets[i] - width / 7, 0);
      g2.setPaint(
          new GradientPaint(
              0, stageY - 40, withAlpha(beam, 120), 0, 0, withAlpha(beam, 0)));
      g2.fillPolygon(polygon);
      g2.setColor(withAlpha(beam, 230));
      g2.fillOval(sources[i] - 9, stageY - 49, 18, 18);
    }
  }

  private static void paintStage(Graphics2D g2, int width, int stageY) {
    g2.setColor(new Color(148, 163, 184, 90));
    g2.setStroke(new BasicStroke(3f));
    g2.drawLine(width / 8, stageY - 40, width * 7 / 8, stageY - 40);
    g2.setPaint(
        new GradientPaint(
            0, stageY, new Color(59, 130, 246, 110), 0, stageY + 40, new Color(17, 24, 39, 0)));
    g2.fillRect(0, stageY, width, 60);
    g2.setColor(new Color(30, 41, 59));
    g2.fillRect(width / 10, stageY, width * 8 / 10, 10);
  }

  private static void paintCrowd(Graphics2D g2, int width, int height, int stageY) {
    Random random = new Random(11);
    int rows = 3;
    for (int row = 0; row < rows; row++) {
      int baseY = stageY + 40 + row * (height - stageY) / (rows + 1);
      int headSize = 22 + row * 6;
      int alpha = 170 + row * 30;
      g2.setColor(new Color(CROWD.getRed(), CROWD.getGreen(), CROWD.getBlue(), alpha));
      for (int x = -headSize; x < width + headSize; x += headSize + random.nextInt(headSize)) {
        int y = baseY + random.nextInt(10);
        g2.fill(new Ellipse2D.Double(x, y, headSize, headSize));
        g2.fill(
            new RoundRectangle2D.Double(
                x - headSize * 0.45, y + headSize * 0.9, headSize * 1.9, height, 24, 24));
        if (random.nextInt(5) == 0) {
          g2.setStroke(new BasicStroke(headSize / 4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
          g2.drawLine(x + headSize, y + headSize, x + headSize + 8, y - headSize);
        }
      }
    }
  }

  private static void paintTicket(Graphics2D g2, int width, int height) {
    double ticketWidth = Math.min(260, width * 0.42);
    double ticketHeight = ticketWidth * 0.42;
    double x = width - ticketWidth - width * 0.08;
    double y = height * 0.44;
    Graphics2D ticket = (Graphics2D) g2.create();
    ticket.rotate(Math.toRadians(-8), x + ticketWidth / 2, y + ticketHeight / 2);
    Area shape = new Area(new RoundRectangle2D.Double(x, y, ticketWidth, ticketHeight, 18, 18));
    double notchX = x + ticketWidth * 0.68;
    double notch = 18;
    shape.subtract(new Area(new Ellipse2D.Double(notchX - notch / 2, y - notch / 2, notch, notch)));
    shape.subtract(
        new Area(
            new Ellipse2D.Double(notchX - notch / 2, y + ticketHeight - notch / 2, notch, notch)));
    ticket.setPaint(
        new GradientPaint(
            (float) x, (float) y, new Color(251, 191, 36),
            (float) (x + ticketWidth), (float) (y + ticketHeight), new Color(244, 114, 182)));
    ticket.fill(shape);
    ticket.setColor(new Color(15, 23, 42, 150));
    ticket.setStroke(
        new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {5f, 6f}, 0));
    ticket.drawLine(
        (int) notchX, (int) (y + notch / 2 + 2), (int) notchX, (int) (y + ticketHeight - notch / 2 - 2));
    ticket.setColor(new Color(15, 23, 42, 210));
    ticket.setFont(UiTheme.font((int) (ticketHeight * 0.2), Font.BOLD));
    ticket.drawString("HATPASS", (int) (x + 18), (int) (y + ticketHeight * 0.42));
    double barX = x + 18;
    Random random = new Random(3);
    while (barX < notchX - 22) {
      int bar = 1 + random.nextInt(4);
      ticket.fillRect((int) barX, (int) (y + ticketHeight * 0.58), bar, (int) (ticketHeight * 0.26));
      barX += bar + 2 + random.nextInt(3);
    }
    ticket.dispose();
  }

  private static Color withAlpha(Color color, int alpha) {
    return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
  }
}
