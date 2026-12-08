package com.cen302.eticket.ui.admin;

import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.DashboardStats;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.component.CardGrid;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import com.cen302.eticket.ui.table.TableFactory;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

/** Sales report section: totals, all orders and the CSV export. */
public class AdminSalesPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final TicketService ticketService;
  private final JTable orders = TableFactory.modernTable();
  private final JLabel revenue = UiComponents.metricValue("0 TL");
  private final JLabel sold = UiComponents.metricValue("0");
  private final JLabel orderCount = UiComponents.metricValue("0");
  private final JLabel cancelled = UiComponents.metricValue("0");

  /** Creates the section; {@code exportAction} writes the CSV file. */
  public AdminSalesPanel(TicketService ticketService, Runnable exportAction) {
    super(new BorderLayout(0, 14));
    this.ticketService = ticketService;
    setOpaque(false);
    setBorder(new EmptyBorder(12, 24, 22, 24));
    CardGrid grid = new CardGrid(200, 112, 14);
    grid.add(UiComponents.metricCard(
        Messages.get("active_rev"), revenue, Messages.get("active_rev_desc"), UiTheme.BLUE));
    grid.add(UiComponents.metricCard(
        Messages.get("tickets_sold"), sold, Messages.get("tickets_sold_desc"), UiTheme.GREEN));
    grid.add(UiComponents.metricCard(
        Messages.get("orders_total"), orderCount, Messages.get("orders_total_desc"),
        UiTheme.AMBER));
    grid.add(UiComponents.metricCard(
        Messages.get("orders_cancelled"), cancelled, Messages.get("orders_cancelled_desc"),
        UiTheme.RED));
    JPanel top = new JPanel(new BorderLayout());
    top.setOpaque(false);
    top.add(grid, BorderLayout.CENTER);
    add(top, BorderLayout.NORTH);
    add(
        UiComponents.tableCard(
            Messages.get("sales_report"), Messages.get("sales_report_desc"), orders),
        BorderLayout.CENTER);
    ModernButton export = UiComponents.button(Messages.get("export_csv"), UiTheme.BLUE_DARK);
    export.setName("export-csv");
    export.addActionListener(event -> exportAction.run());
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    actions.setOpaque(false);
    actions.add(export);
    actions.add(javax.swing.Box.createHorizontalStrut(14));
    actions.add(UiComponents.label(Messages.get("export_hint"), 12, Font.PLAIN, UiTheme.MUTED));
    add(actions, BorderLayout.SOUTH);
  }

  /** Reloads totals and orders. */
  public void refresh() {
    List<TicketOrder> all = ticketService.allOrders();
    TableFactory.loadOrders(orders, all, true, ticketService);
    DashboardStats stats = ticketService.dashboardStats();
    revenue.setText(stats.revenue() + " TL");
    sold.setText(String.valueOf(stats.soldTickets()));
    orderCount.setText(String.valueOf(all.size()));
    cancelled.setText(
        String.valueOf(all.stream().filter(o -> o.getStatus() == OrderStatus.CANCELLED).count()));
  }
}
