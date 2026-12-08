package com.cen302.eticket.ui.user;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.ui.component.UiTheme;
import com.cen302.eticket.ui.table.AvailabilityFormatter;
import com.cen302.eticket.ui.table.StatusCell;
import com.cen302.eticket.ui.table.StatusTone;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JComponent;

/** Clickable event summary: category, status, name, venue, date and starting price. */
public class EventCard extends JComponent {
  private static final long serialVersionUID = 1L;
  /** Card height used by the grid. */
  public static final int HEIGHT = 178;

  private final EventTicket ticket;
  private final boolean past;
  private final StatusCell status;
  private final Runnable onSelect;
  private boolean selected;
  private boolean hover;

  /** Creates a card; {@code onSelect} runs when the card is clicked. */
  public EventCard(EventTicket ticket, boolean past, Runnable onSelect) {
    this.ticket = ticket;
    this.past = past;
    this.status = AvailabilityFormatter.availability(ticket, past);
    this.onSelect = onSelect;
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setToolTipText(
        ticket.getActivityName() + " · " + ticket.getVenue() + " · " + status.text());
    setFocusable(true);
    getAccessibleContext().setAccessibleName(ticket.getActivityName() + ", " + status.text());
    addKeyListener(
        new java.awt.event.KeyAdapter() {
          @Override
          public void keyPressed(java.awt.event.KeyEvent event) {
            int key = event.getKeyCode();
            if (key == java.awt.event.KeyEvent.VK_ENTER || key == java.awt.event.KeyEvent.VK_SPACE) {
              EventCard.this.onSelect.run();
            }
          }
        });
    addFocusListener(
        new java.awt.event.FocusAdapter() {
          @Override
          public void focusGained(java.awt.event.FocusEvent event) {
            repaint();
          }

          @Override
          public void focusLost(java.awt.event.FocusEvent event) {
            repaint();
          }
        });
    addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent event) {
            requestFocusInWindow();
            EventCard.this.onSelect.run();
          }

          @Override
          public void mouseEntered(MouseEvent event) {
            hover = true;
            repaint();
          }

          @Override
          public void mouseExited(MouseEvent event) {
            hover = false;
            repaint();
          }
        });
  }

  public EventTicket ticket() {
    return ticket;
  }

  /** Status shown on the card (past, sold out, few left or available). */
  public StatusCell status() {
    return status;
  }

  @Override
  public javax.accessibility.AccessibleContext getAccessibleContext() {
    if (accessibleContext == null) {
      accessibleContext =
          new AccessibleJComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            public javax.accessibility.AccessibleRole getAccessibleRole() {
              return javax.accessibility.AccessibleRole.PUSH_BUTTON;
            }
          };
    }
    return accessibleContext;
  }

  /** Marks the card as the current selection. */
  public void setSelected(boolean selected) {
    this.selected = selected;
    repaint();
  }

  /** Lowest price among the ticket classes. */
  static BigDecimal startingPrice(EventTicket ticket) {
    return ticket.getPrice().min(ticket.getVipPrice());
  }

  /** Date text in the current language, e.g. "17 Mar 2031 · Mon 20:00". */
  static String dateText(EventTicket ticket) {
    return DateTimeFormatter.ofPattern("d MMM yyyy · EEE HH:mm", currentLocale())
        .format(ticket.getEventTime());
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    UiTheme.applyTextRenderingHints(g2);
    int width = getWidth();
    int height = getHeight();
    Shape card = new RoundRectangle2D.Double(0.5, 0.5, width - 1, height - 1, 18, 18);
    g2.setColor(hover && !selected ? UiTheme.CARD_ALT : UiTheme.CARD);
    g2.fill(card);
    if (past) {
      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
    }
    Color accent = UiTheme.categoryAccent(ticket.getCategory());
    g2.setClip(card);
    g2.setColor(accent);
    g2.fillRect(0, 0, 5, height);
    g2.setClip(null);

    int left = 20;
    int right = width - 16;
    g2.setFont(UiTheme.font(11, Font.BOLD));
    g2.setColor(accent);
    String category = Messages.get(ticket.getCategory()).toUpperCase(currentLocale());
    int chipWidth = paintChip(g2, right, 14);
    g2.setFont(UiTheme.font(11, Font.BOLD));
    g2.setColor(accent);
    g2.drawString(fit(g2, category, right - chipWidth - left - 10), left, 30);

    g2.setFont(UiTheme.font(17, Font.BOLD));
    g2.setColor(UiTheme.INK);
    g2.drawString(fit(g2, ticket.getActivityName(), right - left), left, 60);
    g2.setFont(UiTheme.font(13, Font.PLAIN));
    g2.setColor(UiTheme.MUTED);
    g2.drawString(fit(g2, ticket.getVenue(), right - left), left, 84);
    g2.setColor(UiTheme.INK_SOFT);
    g2.drawString(fit(g2, dateText(ticket), right - left), left, 106);

    g2.setColor(UiTheme.LINE);
    g2.drawLine(left, 122, right, 122);
    g2.setFont(UiTheme.font(11, Font.PLAIN));
    g2.setColor(UiTheme.MUTED);
    g2.drawString(Messages.get("card_from"), left, 142);
    g2.setFont(UiTheme.font(18, Font.BOLD));
    g2.setColor(UiTheme.INK);
    g2.drawString(startingPrice(ticket).toPlainString() + " TL", left, 164);
    g2.setFont(UiTheme.font(11, Font.PLAIN));
    g2.setColor(UiTheme.MUTED);
    String stock = Messages.get("card_stock", ticket.getStock(), ticket.getVipStock());
    FontMetrics metrics = g2.getFontMetrics();
    g2.drawString(stock, right - metrics.stringWidth(stock), 164);

    g2.setComposite(AlphaComposite.SrcOver);
    if (selected || hover || isFocusOwner()) {
      g2.setColor(selected ? UiTheme.BLUE : new Color(71, 85, 105));
      g2.setStroke(new BasicStroke(selected ? 2f : 1.2f));
      g2.draw(new RoundRectangle2D.Double(1, 1, width - 2, height - 2, 18, 18));
    } else {
      g2.setColor(UiTheme.LINE);
      g2.draw(card);
    }
    g2.dispose();
  }

  private int paintChip(Graphics2D g2, int right, int top) {
    g2.setFont(UiTheme.font(11, Font.BOLD));
    FontMetrics metrics = g2.getFontMetrics();
    String text = fit(g2, chipText(), Math.max(60, getWidth() / 2));
    int chipWidth = metrics.stringWidth(text) + 18;
    int x = right - chipWidth;
    g2.setColor(chipBackground(status.tone()));
    g2.fillRoundRect(x, top, chipWidth, 22, 22, 22);
    g2.setColor(AvailabilityFormatter.color(status.tone()));
    g2.drawString(text, x + 9, top + 15);
    return chipWidth;
  }

  /**
   * Short badge text; the stock counts are already shown at the bottom of the card and the
   * full status is in the tooltip.
   */
  public String chipText() {
    return switch (status.tone()) {
      case WARNING -> Messages.get("low_stock_chip");
      case POSITIVE -> Messages.get("available");
      default -> status.text();
    };
  }

  private static Color chipBackground(StatusTone tone) {
    return switch (tone) {
      case POSITIVE -> UiTheme.STATUS_POSITIVE_BG;
      case WARNING -> UiTheme.STATUS_WARNING_BG;
      case DANGER -> UiTheme.STATUS_DANGER_BG;
      case MUTED, NORMAL -> UiTheme.STATUS_MUTED_BG;
    };
  }

  private static Locale currentLocale() {
    return Messages.isTurkish() ? Locale.forLanguageTag("tr-TR") : Locale.ENGLISH;
  }

  /** Shortens text with an ellipsis so it fits the given width. */
  static String fit(Graphics2D g2, String text, int maxWidth) {
    FontMetrics metrics = g2.getFontMetrics();
    if (metrics.stringWidth(text) <= maxWidth) {
      return text;
    }
    String ellipsis = "…";
    int end = text.length();
    while (end > 0 && metrics.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
      end--;
    }
    return text.substring(0, end) + ellipsis;
  }
}
