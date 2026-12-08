package com.cen302.eticket.service;

import com.cen302.eticket.domain.EventTicket;
import java.math.BigDecimal;

public class StandardPricingStrategy implements PricingStrategy {
  private final TicketService ticketService;

  public StandardPricingStrategy(TicketService ticketService) {
    this.ticketService = ticketService;
  }

  @Override
  public PricingResult calculate(EventTicket ticket, int quantity, String promoCode) {
    BigDecimal subTotal = ticket.getPrice().multiply(BigDecimal.valueOf(quantity));
    return ticketService.priceWithDiscount(subTotal, promoCode);
  }
}
