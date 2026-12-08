package com.cen302.eticket.ui.user;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.CategoryOptions;
import com.cen302.eticket.ui.component.CardGrid;
import com.cen302.eticket.ui.component.RoundedPanel;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Event discovery: search and filters, event cards and the purchase panel. */
public class EventsPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final TicketService ticketService;
  private final JTextField search = UiComponents.textField("");
  private final JComboBox<String> category = new JComboBox<>(CategoryOptions.FILTER_OPTIONS);
  private final JCheckBox onSaleOnly = new JCheckBox(Messages.get("filter_on_sale"));
  private final JLabel count = UiComponents.label(" ", 13, Font.PLAIN, UiTheme.MUTED);
  private final CardGrid grid = new CardGrid(250, EventCard.HEIGHT, 14);
  private final PurchasePanel purchase;
  private final List<EventCard> cards = new ArrayList<>();
  private int selectedId = -1;

  /** Creates the section; purchases are handed to {@code buyAction}. */
  public EventsPanel(
      TicketService ticketService, Consumer<PurchasePanel.PurchaseRequest> buyAction) {
    super(new BorderLayout(16, 14));
    this.ticketService = ticketService;
    this.purchase = new PurchasePanel(ticketService, buyAction);
    setOpaque(false);
    setBorder(new EmptyBorder(12, 24, 22, 24));
    add(filters(), BorderLayout.NORTH);
    JScrollPane cardScroll = new JScrollPane(grid);
    cardScroll.setBorder(BorderFactory.createEmptyBorder());
    cardScroll.setOpaque(false);
    cardScroll.getViewport().setOpaque(false);
    cardScroll.getVerticalScrollBar().setUnitIncrement(24);
    add(cardScroll, BorderLayout.CENTER);
    purchase.setPreferredSize(new Dimension(370, 0));
    add(purchase, BorderLayout.EAST);
  }

  /** Reloads the cards and keeps the selection if the event is still listed. */
  public void refresh() {
    String selectedCategory = (String) category.getSelectedItem();
    List<EventTicket> tickets =
        new ArrayList<>(ticketService.searchTickets(search.getText(), selectedCategory));
    if (onSaleOnly.isSelected()) {
      tickets.removeIf(ticket -> ticketService.isPast(ticket)
          || ticket.getStock() + ticket.getVipStock() <= 0);
    }
    tickets.sort(
        Comparator.comparing((EventTicket ticket) -> ticketService.isPast(ticket))
            .thenComparing(EventTicket::getEventTime));
    grid.removeAll();
    cards.clear();
    for (EventTicket ticket : tickets) {
      EventCard card = new EventCard(ticket, ticketService.isPast(ticket), () -> select(ticket));
      card.setSelected(ticket.getId() == selectedId);
      cards.add(card);
      grid.add(card);
    }
    count.setText(Messages.get("events_count", tickets.size()));
    grid.revalidate();
    grid.repaint();
    purchase.show(
        tickets.stream().filter(ticket -> ticket.getId() == selectedId).findFirst().orElse(null));
  }

  /** Selects an event by id (used after purchases and by tools). */
  public void select(EventTicket ticket) {
    selectedId = ticket == null ? -1 : ticket.getId();
    for (EventCard card : cards) {
      card.setSelected(card.ticket().getId() == selectedId);
    }
    purchase.show(ticket);
  }

  public PurchasePanel purchasePanel() {
    return purchase;
  }

  /** Cards currently shown, in display order. */
  public List<EventCard> cards() {
    return List.copyOf(cards);
  }

  private JPanel filters() {
    RoundedPanel bar = new RoundedPanel(16, UiTheme.CARD);
    bar.setLayout(new BorderLayout());
    bar.setBorder(new EmptyBorder(6, 12, 6, 16));
    JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
    left.setOpaque(false);
    search.setPreferredSize(new Dimension(260, 38));
    search.putClientProperty("JTextField.placeholderText", Messages.get("search_placeholder"));
    search.getDocument().addDocumentListener(onChange(this::refresh));
    category.setPreferredSize(new Dimension(150, 38));
    category.setFont(UiTheme.font(14, Font.PLAIN));
    category.setRenderer(categoryRenderer());
    category.addActionListener(event -> refresh());
    onSaleOnly.setOpaque(false);
    onSaleOnly.setForeground(UiTheme.INK);
    onSaleOnly.setFont(UiTheme.font(13, Font.PLAIN));
    onSaleOnly.addActionListener(event -> refresh());
    left.add(search);
    left.add(category);
    left.add(onSaleOnly);
    bar.add(left, BorderLayout.CENTER);
    bar.add(count, BorderLayout.EAST);
    return bar;
  }

  private static javax.swing.ListCellRenderer<? super String> categoryRenderer() {
    return new javax.swing.DefaultListCellRenderer() {
      private static final long serialVersionUID = 1L;

      @Override
      public Component getListCellRendererComponent(
          JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof String key) {
          setText("All".equals(key) ? Messages.get("category_all") : Messages.get(key));
        }
        return this;
      }
    };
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
}
