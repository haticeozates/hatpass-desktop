package com.cen302.eticket.service;

import com.cen302.eticket.domain.EventTicket;

public interface PricingStrategy {
  PricingResult calculate(EventTicket ticket, int quantity, String promoCode);
}
