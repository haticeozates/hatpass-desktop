package com.cen302.eticket.domain.decorator;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketClass;
import java.math.BigDecimal;

/** The ticket part of a purchase: ticket price after any discount, for a given quantity. */
public class BaseTicketItem implements PurchasableItem {
  private final EventTicket ticket;
  private final TicketClass ticketClass;
  private final BigDecimal basePrice;
  private final int quantity;

  /** Creates the base item; {@code basePrice} is the total for all tickets. */
  public BaseTicketItem(
      EventTicket ticket, TicketClass ticketClass, BigDecimal basePrice, int quantity) {
    this.ticket = ticket;
    this.ticketClass = ticketClass;
    this.basePrice = basePrice;
    this.quantity = quantity;
  }

  @Override
  public String getDescription() {
    return ticket.getActivityName() + " (" + ticketClass.name() + ")";
  }

  @Override
  public BigDecimal getPrice() {
    return basePrice;
  }

  @Override
  public int getQuantity() {
    return quantity;
  }
}
