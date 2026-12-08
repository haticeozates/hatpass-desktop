package com.cen302.eticket.ui.user;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.PriceQuote;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.RoundedPanel;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Ticket options for the selected event. The amounts come from the same price calculation
 * that the purchase uses.
 */
public class PurchasePanel extends RoundedPanel {
  private static final long serialVersionUID = 1L;
  private static final int TEXT_WIDTH = 230;

  private final TicketService ticketService;
  private final JLabel eventName = UiComponents.label(" ", 18, Font.BOLD, UiTheme.INK);
  private final JLabel eventMeta = UiComponents.label(" ", 13, Font.PLAIN, UiTheme.MUTED);
  private final JLabel stateLabel = UiComponents.label(" ", 13, Font.BOLD, UiTheme.MUTED);
  private final JRadioButton standardRadio = radio();
  private final JRadioButton vipRadio = radio();
  private final JSpinner quantity = UiComponents.spinner(1, 1, 20);
  private final JCheckBox meal = checkBox(Messages.get("meal_addon"));
  private final JCheckBox fastTrack = checkBox(Messages.get("fast_track_addon"));
  private final JTextField promoCode = UiComponents.textField("");
  private final JLabel promoStatus = UiComponents.label(" ", 12, Font.PLAIN, UiTheme.MUTED);
  private final JLabel ticketsLine = UiComponents.label(" ", 13, Font.PLAIN, UiTheme.INK_SOFT);
  private final JLabel ticketsValue = value(13, Font.PLAIN);
  private final JLabel discountValue = value(13, Font.PLAIN);
  private final JLabel addOnsValue = value(13, Font.PLAIN);
  private final JLabel totalValue = value(22, Font.BOLD);
  private final ModernButton buyButton =
      UiComponents.button(Messages.get("buy_confirm_btn"), UiTheme.GREEN);
  private final JPanel options = new JPanel(new GridBagLayout());
  private final JPanel summary = new JPanel(new GridBagLayout());
  private javax.swing.JScrollPane optionsScroll;
  private EventTicket ticket;

  /** Creates the panel; {@code buyAction} receives the confirmed purchase request. */
  public PurchasePanel(TicketService ticketService, Consumer<PurchaseRequest> buyAction) {
    super(18, UiTheme.CARD);
    this.ticketService = ticketService;
    setLayout(new BorderLayout());
    setBorder(new EmptyBorder(16, 18, 16, 18));
    ButtonGroup classes = new ButtonGroup();
    classes.add(standardRadio);
    classes.add(vipRadio);
    standardRadio.setSelected(true);
    promoCode.putClientProperty("JTextField.placeholderText", "SAVE20");
    buyButton.setName("buy-confirm");
    build();
    standardRadio.addActionListener(event -> updateQuantityAndPrice());
    vipRadio.addActionListener(event -> updateQuantityAndPrice());
    quantity.addChangeListener(event -> updatePrice());
    meal.addActionListener(event -> updatePrice());
    fastTrack.addActionListener(event -> updatePrice());
    promoCode.getDocument().addDocumentListener(onChange(this::updatePrice));
    buyButton.addActionListener(event -> request().ifPresent(buyAction));
    show(null);
  }

  /** Shows the options for an event, or a hint when nothing is selected. */
  public void show(EventTicket selected) {
    ticket = selected;
    optionsScroll.setVisible(selected != null);
    summary.setVisible(selected != null);
    revalidate();
    if (selected == null) {
      eventName.setText(Messages.get("purchase_title"));
      eventMeta.setText(wrap(Messages.get("purchase_empty")));
      stateLabel.setText(" ");
      stateLabel.setVisible(false);
      return;
    }
    eventName.setText(wrapText(selected.getActivityName()));
    eventMeta.setText(wrap(escape(selected.getVenue()) + " · " + EventCard.dateText(selected)));
    boolean past = ticketService.isPast(selected);
    standardRadio.setText(
        classText(TicketClass.STANDARD, selected.getPrice(), selected.getStock()));
    vipRadio.setText(classText(TicketClass.VIP, selected.getVipPrice(), selected.getVipStock()));
    boolean standardOpen = !past && selected.getStock() > 0;
    boolean vipOpen = !past && selected.getVipStock() > 0;
    standardRadio.setEnabled(standardOpen);
    vipRadio.setEnabled(vipOpen);
    if (!standardOpen && vipOpen) {
      vipRadio.setSelected(true);
    } else if (standardOpen && !vipOpen) {
      standardRadio.setSelected(true);
    }
    if (past) {
      stateLabel.setForeground(UiTheme.MUTED);
      stateLabel.setText(Messages.get("purchase_past"));
    } else if (!standardOpen && !vipOpen) {
      stateLabel.setForeground(UiTheme.RED);
      stateLabel.setText(Messages.get("purchase_sold_out"));
    } else {
      stateLabel.setText(" ");
    }
    stateLabel.setVisible(past || (!standardOpen && !vipOpen));
    updateQuantityAndPrice();
  }

  /** Clears the extras and the promo code after a purchase. */
  public void resetChoices() {
    quantity.setValue(1);
    meal.setSelected(false);
    fastTrack.setSelected(false);
    promoCode.setText("");
  }

  /** Total currently shown to the user (for tests and screenshots). */
  public String totalText() {
    return totalValue.getText();
  }

  private boolean canBuy() {
    return ticket != null
        && !ticketService.isPast(ticket)
        && ticketService.availableStock(ticket, selectedClass()) > 0;
  }

  private TicketClass selectedClass() {
    return vipRadio.isSelected() ? TicketClass.VIP : TicketClass.STANDARD;
  }

  private Optional<PurchaseRequest> request() {
    if (!canBuy()) {
      return Optional.empty();
    }
    return Optional.of(
        new PurchaseRequest(
            ticket,
            selectedClass(),
            (Integer) quantity.getValue(),
            promoCode.getText().trim(),
            meal.isSelected(),
            fastTrack.isSelected()));
  }

  private void updateQuantityAndPrice() {
    int stock = ticket == null || ticketService.isPast(ticket)
        ? 0
        : ticketService.availableStock(ticket, selectedClass());
    SpinnerNumberModel model = (SpinnerNumberModel) quantity.getModel();
    int max = Math.max(1, Math.min(20, stock));
    if ((Integer) model.getValue() > max) {
      model.setValue(max);
    }
    model.setMaximum(max);
    quantity.setEnabled(stock > 0);
    updatePrice();
  }

  private void updatePrice() {
    boolean open = canBuy();
    buyButton.setEnabled(open);
    meal.setEnabled(open);
    fastTrack.setEnabled(open);
    promoCode.setEnabled(open);
    if (!open) {
      setAmounts(null);
      promoStatus.setText(" ");
      return;
    }
    try {
      PriceQuote quote =
          ticketService.quote(
              ticket,
              (Integer) quantity.getValue(),
              selectedClass(),
              promoCode.getText().trim(),
              meal.isSelected(),
              fastTrack.isSelected());
      setAmounts(quote);
      if (quote.promoCode().isEmpty()) {
        promoStatus.setText(" ");
      } else {
        promoStatus.setForeground(UiTheme.GREEN);
        promoStatus.setText(
            Messages.get("promo_applied", quote.discountPercentage().stripTrailingZeros()
                .toPlainString()));
      }
    } catch (IllegalArgumentException ex) {
      setAmounts(null);
      buyButton.setEnabled(false);
      promoStatus.setForeground(UiTheme.RED);
      promoStatus.setText(wrapText(ex.getMessage()));
    }
  }

  private void setAmounts(PriceQuote quote) {
    if (quote == null) {
      ticketsLine.setText(Messages.get("line_tickets", 0, "-"));
      ticketsValue.setText("-");
      discountValue.setText("-");
      addOnsValue.setText("-");
      totalValue.setText("-");
      return;
    }
    ticketsLine.setText(
        Messages.get("line_tickets", quote.quantity(), quote.unitPrice().toPlainString()));
    ticketsValue.setText(money(quote.ticketSubtotal()));
    discountValue.setText(
        quote.discountAmount().signum() == 0 ? money(BigDecimal.ZERO)
            : "-" + money(quote.discountAmount()));
    discountValue.setForeground(
        quote.discountAmount().signum() == 0 ? UiTheme.INK_SOFT : UiTheme.GREEN);
    addOnsValue.setText(money(quote.addOnTotal()));
    totalValue.setText(money(quote.grandTotal()));
  }

  private void build() {
    JPanel header = new JPanel(new GridBagLayout());
    header.setOpaque(false);
    addRow(header, eventName, 0, 0);
    addRow(header, eventMeta, 1, 4);
    addRow(header, stateLabel, 2, 4);
    add(header, BorderLayout.NORTH);

    options.setOpaque(false);
    int row = 0;
    standardRadio.setToolTipText(Messages.get("label_ticket_class"));
    vipRadio.setToolTipText(Messages.get("label_ticket_class"));
    addRow(options, standardRadio, row++, 8);
    addRow(options, vipRadio, row++, 2);
    addRow(options, inline("label_quantity", quantity, 96), row++, 10);
    addRow(options, sectionLabel("label_addons"), row++, 12);
    addRow(options, meal, row++, 4);
    addRow(options, fastTrack, row++, 0);
    addRow(options, promoRow(), row++, 12);
    addRow(options, promoStatus, row, 2);
    optionsScroll = UiComponents.scrollableCard(options);
    add(optionsScroll, BorderLayout.CENTER);
    summary.setOpaque(false);
    addRow(summary, breakdown(), 0, 8);
    addRow(summary, buyButton, 1, 10);
    addRow(summary, note(), 2, 8);
    add(summary, BorderLayout.SOUTH);
  }

  private JPanel breakdown() {
    JPanel lines = new JPanel(new GridBagLayout());
    lines.setOpaque(false);
    lines.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.LINE),
            new EmptyBorder(10, 0, 0, 0)));
    addLine(lines, ticketsLine, ticketsValue, 0);
    addLine(lines, text("line_discount"), discountValue, 1);
    addLine(lines, text("line_addons"), addOnsValue, 2);
    JLabel total = UiComponents.label(Messages.get("line_total"), 16, Font.BOLD, UiTheme.INK);
    addLine(lines, total, totalValue, 3);
    totalValue.setName("purchase-total");
    return lines;
  }

  private static JPanel inline(String key, Component field, int fieldWidth) {
    JPanel row = new JPanel(new BorderLayout(12, 0));
    row.setOpaque(false);
    JLabel label = sectionLabel(key);
    label.setLabelFor(field);
    row.add(label, BorderLayout.CENTER);
    field.setPreferredSize(new java.awt.Dimension(fieldWidth, field.getPreferredSize().height));
    row.add(field, BorderLayout.EAST);
    return row;
  }

  private JPanel promoRow() {
    JPanel row = new JPanel(new BorderLayout(12, 0));
    row.setOpaque(false);
    JLabel label = sectionLabel("promo_code");
    label.setLabelFor(promoCode);
    row.add(label, BorderLayout.WEST);
    row.add(promoCode, BorderLayout.CENTER);
    return row;
  }

  private static JPanel note() {
    RoundedPanel note = new RoundedPanel(12, UiTheme.NOTE_BG);
    note.setLayout(new BorderLayout());
    note.setBorder(new EmptyBorder(8, 12, 8, 12));
    note.add(
        UiComponents.label(
            "<html><div style='width:" + (TEXT_WIDTH - 20) + "px'>"
                + Messages.get("no_payment_note") + "</div></html>",
            12,
            Font.PLAIN,
            UiTheme.INK_SOFT),
        BorderLayout.CENTER);
    note.setName("no-payment-note");
    return note;
  }

  private static void addLine(JPanel panel, JLabel name, JLabel amount, int row) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.weightx = 1.0;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(row == 0 ? 0 : (row == 3 ? 8 : 4), 0, 0, 12);
    panel.add(name, gbc);
    gbc.gridx = 1;
    gbc.weightx = 0;
    gbc.anchor = GridBagConstraints.EAST;
    gbc.insets = new Insets(row == 0 ? 0 : (row == 3 ? 8 : 4), 0, 0, 0);
    panel.add(amount, gbc);
  }

  private static void addRow(JPanel panel, Component component, int row, int top) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(top, 0, 0, 0);
    panel.add(component, gbc);
  }

  private static String classText(TicketClass ticketClass, BigDecimal price, int stock) {
    String name = Messages.get(ticketClass.messageKey());
    return stock > 0
        ? Messages.get("class_option", name, price.toPlainString(), stock)
        : Messages.get("class_sold_out", name);
  }

  private static String money(BigDecimal amount) {
    return amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString() + " TL";
  }

  private static String wrap(String html) {
    return "<html><div style='width:" + TEXT_WIDTH + "px'>" + html + "</div></html>";
  }

  private static String wrapText(String text) {
    return wrap(escape(text));
  }

  private static String escape(String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  private static JLabel sectionLabel(String key) {
    return UiComponents.label(Messages.get(key), 12, Font.BOLD, UiTheme.MUTED);
  }

  private static JLabel text(String key) {
    return UiComponents.label(Messages.get(key), 13, Font.PLAIN, UiTheme.INK_SOFT);
  }

  private static JLabel value(int size, int style) {
    JLabel label = UiComponents.label("-", size, style, UiTheme.INK);
    label.setHorizontalAlignment(SwingConstants.RIGHT);
    return label;
  }

  private static JRadioButton radio() {
    JRadioButton button = new JRadioButton();
    button.setFont(UiTheme.font(13, Font.BOLD));
    button.setForeground(UiTheme.INK);
    button.setOpaque(false);
    return button;
  }

  private static JCheckBox checkBox(String text) {
    JCheckBox box = new JCheckBox(text);
    box.setFont(UiTheme.font(13, Font.PLAIN));
    box.setForeground(UiTheme.INK);
    box.setOpaque(false);
    return box;
  }

  private static DocumentListener onChange(Runnable action) {
    return new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent event) {
        action.run();
      }

      @Override
      public void removeUpdate(DocumentEvent event) {
        action.run();
      }

      @Override
      public void changedUpdate(DocumentEvent event) {
        action.run();
      }
    };
  }

  /** What the user chose to buy. */
  public record PurchaseRequest(
      EventTicket ticket,
      TicketClass ticketClass,
      int quantity,
      String promoCode,
      boolean withMeal,
      boolean withFastTrack) {}
}
