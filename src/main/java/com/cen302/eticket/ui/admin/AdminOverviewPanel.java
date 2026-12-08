package com.cen302.eticket.ui.admin;

import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.DashboardStats;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.component.CardGrid;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import com.cen302.eticket.ui.table.TableFactory;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

/** Overview section: key figures, upcoming events and the latest orders. */
public class AdminOverviewPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int LIST_SIZE = 8;

  private final TicketService ticketService;
  private final JLabel revenue = UiComponents.metricValue("0 TL");
  private final JLabel sold = UiComponents.metricValue("0");
  private final JLabel stock = UiComponents.metricValue("0");
  private final JLabel events = UiComponents.metricValue("0");
  private final JLabel critical = UiComponents.metricValue("0");
  private final JTable upcoming = TableFactory.modernTable();
  private final JTable recent = TableFactory.modernTable();

  /** Creates the section. */
  public AdminOverviewPanel(TicketService ticketService) {
    super(new BorderLayout(0, 14));
    this.ticketService = ticketService;
    setOpaque(false);
    setBorder(new EmptyBorder(12, 24, 22, 24));
    add(metrics(), BorderLayout.NORTH);
    JPanel lists = new JPanel(new GridLayout(1, 2, 14, 0));
    lists.setOpaque(false);
    lists.add(
        UiComponents.tableCard(
            Messages.get("upcoming_events"), Messages.get("upcoming_events_desc"), upcoming));
    lists.add(
        UiComponents.tableCard(
            Messages.get("recent_orders"), Messages.get("recent_orders_desc"), recent));
    add(lists, BorderLayout.CENTER);
  }

  /** Reloads figures and lists. */
  public void refresh() {
    DashboardStats stats = ticketService.dashboardStats();
    revenue.setText(stats.revenue() + " TL");
    sold.setText(String.valueOf(stats.soldTickets()));
    stock.setText(String.valueOf(stats.availableStock()));
    events.setText(String.valueOf(stats.eventCount()));
    critical.setText(String.valueOf(stats.criticalStockCount()));
    List<com.cen302.eticket.domain.EventTicket> next =
        ticketService.upcomingTickets(ticketService.searchTickets(""));
    TableFactory.loadCompactEvents(
        upcoming, next.subList(0, Math.min(LIST_SIZE, next.size())), ticketService::isPast);
    List<TicketOrder> orders = ticketService.allOrders();
    TableFactory.loadCompactOrders(
        recent, orders.subList(0, Math.min(LIST_SIZE, orders.size())), ticketService);
  }

  private JPanel metrics() {
    CardGrid grid = new CardGrid(176, 112, 12);
    grid.add(card("active_rev", revenue, "active_rev_desc", UiTheme.BLUE));
    grid.add(card("tickets_sold", sold, "tickets_sold_desc", UiTheme.GREEN));
    grid.add(card("avail_stock", stock, "avail_stock_desc", UiTheme.AMBER));
    grid.add(card("events", events, "events_desc", new Color(167, 139, 250)));
    grid.add(card("critical_stock", critical, "critical_stock_desc", UiTheme.RED));
    JPanel holder = new JPanel(new BorderLayout());
    holder.setOpaque(false);
    holder.add(grid, BorderLayout.CENTER);
    return holder;
  }

  private static JPanel card(String title, JLabel value, String subtitle, Color accent) {
    return UiComponents.metricCard(Messages.get(title), value, Messages.get(subtitle), accent);
  }
}
