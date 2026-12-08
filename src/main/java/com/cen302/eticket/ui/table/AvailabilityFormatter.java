package com.cen302.eticket.ui.table;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Builds status cells from domain state (enums and numbers), never from translated text. */
public final class AvailabilityFormatter {
  private static final int LOW_STOCK_LIMIT = 5;

  private AvailabilityFormatter() {}

  /** Overall availability of an event. */
  public static StatusCell availability(EventTicket ticket, boolean past) {
    if (past) {
      return new StatusCell(StatusTone.MUTED, Messages.get("status_past_event"));
    }
    int standard = ticket.getStock();
    int vip = ticket.getVipStock();
    if (standard <= 0 && vip <= 0) {
      return new StatusCell(StatusTone.DANGER, Messages.get("sold_out"));
    }
    List<String> warnings = new ArrayList<>();
    if (standard > 0 && standard <= LOW_STOCK_LIMIT) {
      warnings.add(Messages.get("low_stock_standard", standard));
    }
    if (vip > 0 && vip <= LOW_STOCK_LIMIT) {
      warnings.add(Messages.get("low_stock_vip", vip));
    }
    if (!warnings.isEmpty()) {
      return new StatusCell(StatusTone.WARNING, String.join(" / ", warnings));
    }
    if (standard <= 0) {
      return new StatusCell(StatusTone.POSITIVE, Messages.get("standard_sold_vip_available"));
    }
    if (vip <= 0) {
      return new StatusCell(StatusTone.POSITIVE, Messages.get("vip_sold_standard_available"));
    }
    return new StatusCell(StatusTone.POSITIVE, Messages.get("available"));
  }

  /** Availability of one ticket class of an event. */
  public static StatusCell availabilityForClass(
      EventTicket ticket, TicketClass ticketClass, boolean past) {
    if (past) {
      return new StatusCell(StatusTone.MUTED, Messages.get("status_past_event"));
    }
    int stock = ticketClass == TicketClass.VIP ? ticket.getVipStock() : ticket.getStock();
    if (stock <= 0) {
      return new StatusCell(StatusTone.DANGER, Messages.get("sold_out"));
    }
    if (stock <= LOW_STOCK_LIMIT) {
      return new StatusCell(
          StatusTone.WARNING,
          Messages.get(
              ticketClass == TicketClass.VIP ? "low_stock_vip" : "low_stock_standard", stock));
    }
    return new StatusCell(
        StatusTone.POSITIVE,
        Messages.get(ticketClass == TicketClass.VIP ? "vip_available" : "standard_available"));
  }

  /** Status of an order. */
  public static StatusCell orderStatus(OrderStatus status) {
    return status == OrderStatus.CANCELLED
        ? new StatusCell(StatusTone.DANGER, Messages.get("status_cancelled"))
        : new StatusCell(StatusTone.POSITIVE, Messages.get("status_active"));
  }

  /** Status of a promo code. */
  public static StatusCell promoStatus(boolean active) {
    return active
        ? new StatusCell(StatusTone.POSITIVE, Messages.get("promo_active"))
        : new StatusCell(StatusTone.DANGER, Messages.get("promo_inactive"));
  }

  /** Text colour for a tone. */
  public static Color color(StatusTone tone) {
    return switch (tone) {
      case POSITIVE -> UiTheme.GREEN;
      case WARNING -> UiTheme.AMBER;
      case DANGER -> UiTheme.RED;
      case MUTED -> UiTheme.MUTED;
      case NORMAL -> UiTheme.INK;
    };
  }

  public static boolean isCriticalStock(EventTicket ticket, TicketService ticketService) {
    return ticketService.isCriticalStock(ticket.getStock())
        || ticketService.isCriticalStock(ticket.getVipStock());
  }
}
