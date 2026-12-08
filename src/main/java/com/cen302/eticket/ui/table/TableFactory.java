package com.cen302.eticket.ui.table;

import com.cen302.eticket.domain.DiscountCode;
import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.Color;
import java.awt.Component;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public final class TableFactory {
  public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private TableFactory() {}

  /**
   * Creates a styled table. Columns are sized to their content; when the window is too narrow
   * the table scrolls sideways instead of cutting text off.
   */
  public static JTable modernTable() {
    JTable table =
        new JTable() {
          private static final long serialVersionUID = 1L;

          @Override
          public boolean getScrollableTracksViewportWidth() {
            int needed = 0;
            for (int i = 0; i < getColumnModel().getColumnCount(); i++) {
              needed += getColumnModel().getColumn(i).getMinWidth();
            }
            return getParent() == null || needed <= getParent().getWidth();
          }
        };
    table.setRowHeight(34);
    table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
    table.setFillsViewportHeight(true);
    table.setBackground(UiTheme.TABLE_ALT_ROW);
    table.setShowVerticalLines(false);
    table.setShowHorizontalLines(true);
    table.setGridColor(UiTheme.LINE);
    table.setSelectionBackground(UiTheme.BLUE_DARK);
    table.setSelectionForeground(java.awt.Color.WHITE);
    table.setFont(UiTheme.font(13, java.awt.Font.PLAIN));
    table.getTableHeader().setReorderingAllowed(false);
    table.getTableHeader().setFont(UiTheme.font(12, java.awt.Font.BOLD));
    table.getTableHeader().setForeground(UiTheme.MUTED);
    table.getTableHeader().setBackground(UiTheme.CARD);
    table.setDefaultRenderer(Object.class, renderer());
    return table;
  }

  /** Fills the admin ticket table; past events are shown as such. */
  public static void loadAdminTickets(
      JTable table, List<EventTicket> tickets, Predicate<EventTicket> isPast) {
    DefaultTableModel model =
        model(
            Messages.get("col_id"),
            Messages.get("col_category"),
            Messages.get("col_activity"),
            Messages.get("col_venue"),
            Messages.get("col_date"),
            Messages.get("col_price"),
            Messages.get("col_stock"),
            Messages.get("col_vip_price"),
            Messages.get("col_vip_stock"),
            Messages.get("col_status"));
    if (tickets.isEmpty()) {
      model.addRow(new Object[] {"-", "-", Messages.get("no_records"), "-", "-", "-", "-", "-", "-", "-"});
    }
    for (EventTicket ticket : tickets) {
      TicketRow row = ticketRow(ticket, isPast.test(ticket));
      model.addRow(
          new Object[] {
            row.id(),
            row.category(),
            row.activity(),
            row.venue(),
            row.dateTime(),
            row.price(),
            row.stock(),
            row.vipPrice(),
            row.vipStock(),
            row.status()
          });
    }
    table.setModel(model);
    fitColumns(table);
  }

  public static void loadOrders(
      JTable table, List<TicketOrder> orders, boolean includeUser, TicketService ticketService) {
    String[] columns =
        includeUser
            ? new String[] {
              Messages.get("col_id"),
              Messages.get("col_code"),
              Messages.get("col_user"),
              Messages.get("col_activity"),
              Messages.get("col_class"),
              Messages.get("col_qty"),
              Messages.get("col_total"),
              Messages.get("col_promo"),
              Messages.get("col_discount"),
              Messages.get("col_status"),
              Messages.get("col_pur_date")
            }
            : new String[] {
              Messages.get("col_id"),
              Messages.get("col_code"),
              Messages.get("col_activity"),
              Messages.get("col_class"),
              Messages.get("col_qty"),
              Messages.get("col_total"),
              Messages.get("col_promo"),
              Messages.get("col_discount"),
              Messages.get("col_status"),
              Messages.get("col_pur_date")
            };
    DefaultTableModel model = model((Object[]) columns);
    if (orders.isEmpty()) {
      model.addRow(
          includeUser
              ? new Object[] {"-", "-", "-", Messages.get("no_records"), "-", "-", "-", "-", "-", "-", "-"}
              : new Object[] {"-", "-", Messages.get("no_records"), "-", "-", "-", "-", "-", "-", "-"});
    }
    for (TicketOrder order : orders) {
      OrderRow row = orderRow(order, ticketService);
      if (includeUser) {
        model.addRow(
            new Object[] {
              row.id(),
              row.code(),
              row.user(),
              row.activity(),
              row.ticketClass(),
              row.quantity(),
              row.total(),
              row.promo(),
              row.discount(),
              row.status(),
              row.purchaseDate()
            });
      } else {
        model.addRow(
            new Object[] {
              row.id(),
              row.code(),
              row.activity(),
              row.ticketClass(),
              row.quantity(),
              row.total(),
              row.promo(),
              row.discount(),
              row.status(),
              row.purchaseDate()
            });
      }
    }
    table.setModel(model);
    if (!includeUser) {
      hideColumn(table, 0);
    }
    fitColumns(table);
  }

  public static void loadPromos(JTable table, List<DiscountCode> promos) {
    DefaultTableModel model =
        model(Messages.get("col_promo"), Messages.get("col_discount"), Messages.get("col_status"));
    if (promos.isEmpty()) {
      model.addRow(new Object[] {Messages.get("no_records"), "-", "-"});
    }
    for (DiscountCode discountCode : promos) {
      model.addRow(
          new Object[] {
            discountCode.getCode(),
            discountCode.getDiscountPercentage() + "%",
            AvailabilityFormatter.promoStatus(discountCode.isActive())
          });
    }
    table.setModel(model);
    fitColumns(table);
  }

  /** Short event list for the overview: name, date and availability. */
  public static void loadCompactEvents(
      JTable table, List<EventTicket> tickets, Predicate<EventTicket> isPast) {
    DefaultTableModel model =
        model(
            Messages.get("col_activity"),
            Messages.get("col_date"),
            Messages.get("col_status"));
    if (tickets.isEmpty()) {
      model.addRow(new Object[] {Messages.get("no_records"), "-", "-"});
    }
    for (EventTicket ticket : tickets) {
      model.addRow(
          new Object[] {
            ticket.getActivityName(),
            DATE_TIME.format(ticket.getEventTime()),
            AvailabilityFormatter.availability(ticket, isPast.test(ticket))
          });
    }
    table.setModel(model);
    fitColumns(table);
  }

  /** Short order list for the overview: code, user, event, total and status. */
  public static void loadCompactOrders(
      JTable table, List<TicketOrder> orders, TicketService ticketService) {
    DefaultTableModel model =
        model(
            Messages.get("col_code"),
            Messages.get("col_user"),
            Messages.get("col_activity"),
            Messages.get("col_total"),
            Messages.get("col_status"));
    if (orders.isEmpty()) {
      model.addRow(new Object[] {"-", "-", Messages.get("no_records"), "-", "-"});
    }
    for (TicketOrder order : orders) {
      OrderRow row = orderRow(order, ticketService);
      model.addRow(
          new Object[] {row.code(), row.user(), row.activity(), row.total(), row.status()});
    }
    table.setModel(model);
    fitColumns(table);
  }

  /**
   * Sizes every visible column to its header and content. The widths are also the minimum
   * widths, so text is never cut off; extra space is shared out when the table is wider.
   */
  public static void fitColumns(JTable table) {
    TableColumnModel columns = table.getColumnModel();
    for (int column = 0; column < columns.getColumnCount(); column++) {
      TableColumn tableColumn = columns.getColumn(column);
      if (tableColumn.getMaxWidth() == 0) {
        continue;
      }
      Component header =
          table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
              table, tableColumn.getHeaderValue(), false, false, -1, column);
      int width = header.getPreferredSize().width;
      for (int row = 0; row < table.getRowCount(); row++) {
        Component cell = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
        width = Math.max(width, cell.getPreferredSize().width);
      }
      width += 16;
      tableColumn.setMinWidth(width);
      tableColumn.setPreferredWidth(width);
    }
    table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
  }

  public static int selectedId(JTable table) {
    int selected = table.getSelectedRow();
    if (selected < 0) {
      return -1;
    }
    int modelRow = table.convertRowIndexToModel(selected);
    Object value = table.getModel().getValueAt(modelRow, 0);
    try {
      return Integer.parseInt(value.toString());
    } catch (NumberFormatException ex) {
      return -1;
    }
  }

  public static void applyColumnWidths(JTable table, int... widths) {
    for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
      table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }
  }

  public static void hideColumn(JTable table, int viewColumn) {
    if (viewColumn < table.getColumnModel().getColumnCount()) {
      table.getColumnModel().getColumn(viewColumn).setMinWidth(0);
      table.getColumnModel().getColumn(viewColumn).setMaxWidth(0);
      table.getColumnModel().getColumn(viewColumn).setPreferredWidth(0);
    }
  }

  private static TicketRow ticketRow(EventTicket ticket, boolean past) {
    return new TicketRow(
        ticket.getId(),
        Messages.get(ticket.getCategory()),
        ticket.getActivityName(),
        ticket.getVenue(),
        DATE_TIME.format(ticket.getEventTime()),
        ticket.getPrice() + " TL",
        String.valueOf(ticket.getStock()),
        ticket.getVipPrice() + " TL",
        String.valueOf(ticket.getVipStock()),
        AvailabilityFormatter.availability(ticket, past));
  }

  private static OrderRow orderRow(TicketOrder order, TicketService ticketService) {
    String activity =
        ticketService.findTicket(order.getTicketId())
            .map(EventTicket::getActivityName)
            .orElse(Messages.get("deleted_ticket"));
    String username =
        ticketService.findUser(order.getUserId()).map(User::getUsername).orElse(Messages.get("unknown_user"));
    String promo = order.getAppliedPromoCode().isEmpty() ? "-" : order.getAppliedPromoCode();
    String discount = order.getDiscountAmount().signum() > 0 ? order.getDiscountAmount() + " TL" : "-";
    String localizedClass =
        order.getTicketClass() == TicketClass.VIP ? Messages.get("vip") : Messages.get("standard");
    return new OrderRow(
        order.getId(),
        "ETK-" + order.getId(),
        username,
        activity,
        localizedClass,
        order.getQuantity(),
        order.getTotalPrice() + " TL",
        promo,
        discount,
        AvailabilityFormatter.orderStatus(order.getStatus()),
        DATE_TIME.format(order.getPurchaseTime()));
  }

  private static DefaultTableModel model(Object... columns) {
    return new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
  }

  private static DefaultTableCellRenderer renderer() {
    return new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(
          JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component component =
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(new javax.swing.border.EmptyBorder(0, 10, 0, 10));
        setToolTipText(value == null ? null : value.toString());
        if (isSelected) {
          component.setBackground(UiTheme.BLUE_DARK);
          component.setForeground(Color.WHITE);
          return component;
        }
        component.setBackground(rowBackground(rowTone(table, row), row));
        component.setForeground(valueForeground(value, table, column));
        return component;
      }
    };
  }

  private static Color rowBackground(StatusTone tone, int row) {
    if (tone == StatusTone.DANGER) {
      return UiTheme.STATUS_DANGER_BG;
    }
    if (tone == StatusTone.WARNING) {
      return UiTheme.STATUS_WARNING_BG;
    }
    return row % 2 == 0 ? UiTheme.TABLE_ROW : UiTheme.TABLE_ALT_ROW;
  }

  private static Color valueForeground(Object value, JTable table, int column) {
    if (value instanceof StatusCell cell) {
      return AvailabilityFormatter.color(cell.tone());
    }
    if (value instanceof String text && Messages.get("col_category").equals(table.getColumnName(column))) {
      return UiTheme.categoryAccent(text);
    }
    return UiTheme.INK;
  }

  private static StatusTone rowTone(JTable table, int viewRow) {
    if (viewRow < 0) {
      return StatusTone.NORMAL;
    }
    for (int i = 0; i < table.getColumnCount(); i++) {
      if (table.getValueAt(viewRow, i) instanceof StatusCell cell) {
        return cell.tone();
      }
    }
    return StatusTone.NORMAL;
  }
}
