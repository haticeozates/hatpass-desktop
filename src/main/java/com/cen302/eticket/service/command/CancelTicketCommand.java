package com.cen302.eticket.service.command;

import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.service.TicketService;

public class CancelTicketCommand implements Command<Void> {
  private final TicketService ticketService;
  private final User user;
  private final TicketOrder order;

  public CancelTicketCommand(TicketService ticketService, User user, TicketOrder order) {
    this.ticketService = ticketService;
    this.user = user;
    this.order = order;
  }

  @Override
  public Void execute() {
    ticketService.cancelOrder(user, order);
    return null;
  }
}
