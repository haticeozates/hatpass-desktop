package com.cen302.eticket.service.command;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.service.TicketService;

public class PurchaseTicketCommand implements Command<TicketOrder> {
  private final TicketService ticketService;
  private final User user;
  private final EventTicket ticket;
  private final int quantity;
  private final TicketClass ticketClass;
  private final String promoCode;
  private final boolean withMeal;
  private final boolean withFastTrack;

  public PurchaseTicketCommand(
      TicketService ticketService,
      User user,
      EventTicket ticket,
      int quantity,
      TicketClass ticketClass,
      String promoCode,
      boolean withMeal,
      boolean withFastTrack) {
    this.ticketService = ticketService;
    this.user = user;
    this.ticket = ticket;
    this.quantity = quantity;
    this.ticketClass = ticketClass;
    this.promoCode = promoCode;
    this.withMeal = withMeal;
    this.withFastTrack = withFastTrack;
  }

  @Override
  public TicketOrder execute() {
    return ticketService.buyTicket(user, ticket, quantity, ticketClass, promoCode, withMeal, withFastTrack);
  }
}
