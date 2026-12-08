package com.cen302.eticket.ui.user;

import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.service.UserStats;
import com.cen302.eticket.ui.component.CardGrid;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import com.cen302.eticket.ui.table.TableFactory;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Optional;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

/** The user's orders with cancel and receipt actions. */
public class MyTicketsPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final TicketService ticketService;
  private final JTable orderTable = TableFactory.modernTable();
  private final JLabel orderCount = UiComponents.metricValue("0");
  private final JLabel spent = UiComponents.metricValue("0 TL");
  private final JLabel owned = UiComponents.metricValue("0");
  private final ModernButton cancelButton =
      UiComponents.button(Messages.get("cancel_btn"), UiTheme.RED);
  private final ModernButton receiptButton =
      UiComponents.button(Messages.get("download_receipt"), UiTheme.BLUE_DARK);
  private User user;

  /** Creates the section; the actions receive the selected order. */
  public MyTicketsPanel(TicketService ticketService, Runnable cancelAction, Runnable receiptAction) {
    super(new BorderLayout(0, 14));
    this.ticketService = ticketService;
    setOpaque(false);
    setBorder(new EmptyBorder(12, 24, 22, 24));
    cancelButton.setName("cancel-order");
    receiptButton.setName("download-receipt");
    cancelButton.addActionListener(event -> cancelAction.run());
    receiptButton.addActionListener(event -> receiptAction.run());
    add(metrics(), BorderLayout.NORTH);
    add(UiComponents.tableCard(
        Messages.get("order_hist"), Messages.get("my_tickets_hint"), orderTable),
        BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    actions.setOpaque(false);
    actions.add(cancelButton);
    actions.add(javax.swing.Box.createHorizontalStrut(10));
    actions.add(receiptButton);
    add(actions, BorderLayout.SOUTH);
  }

  /** Reloads the user's orders. */
  public void refresh(User current) {
    user = current;
    TableFactory.loadOrders(orderTable, ticketService.ordersFor(current), false, ticketService);
    UserStats stats = ticketService.userStats(current);
    orderCount.setText(String.valueOf(stats.activeOrderCount()));
    owned.setText(String.valueOf(stats.activeTicketQuantity()));
    spent.setText(stats.activeTotal() + " TL");
  }

  /** The order selected in the table, if any. */
  public Optional<TicketOrder> selectedOrder() {
    int id = TableFactory.selectedId(orderTable);
    if (id == -1 || user == null) {
      return Optional.empty();
    }
    return ticketService.ordersFor(user).stream().filter(order -> order.getId() == id).findFirst();
  }

  public JTable table() {
    return orderTable;
  }

  private JPanel metrics() {
    CardGrid metrics = new CardGrid(230, 112, 14);
    metrics.add(
        UiComponents.metricCard(
            Messages.get("my_orders"), orderCount, Messages.get("my_orders_desc"), UiTheme.BLUE));
    metrics.add(
        UiComponents.metricCard(
            Messages.get("my_spent"), spent, Messages.get("my_spent_desc"), UiTheme.GREEN));
    metrics.add(
        UiComponents.metricCard(
            Messages.get("tickets_owned"), owned, Messages.get("tickets_owned_desc"),
            UiTheme.AMBER));
    JPanel holder = new JPanel(new BorderLayout());
    holder.setOpaque(false);
    holder.add(metrics, BorderLayout.CENTER);
    return holder;
  }
}
