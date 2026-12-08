package com.cen302.eticket.service;

import com.cen302.eticket.domain.TicketClass;
import java.math.BigDecimal;

/**
 * Full price calculation for one purchase. The same quote is shown as the preview and
 * used to create the order, so preview, order, receipt and report always agree.
 *
 * <p>The discount applies to the ticket subtotal only; add-on charges are added after the
 * discount and are never discounted.
 */
public record PriceQuote(
    TicketClass ticketClass,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal ticketSubtotal,
    String promoCode,
    BigDecimal discountPercentage,
    BigDecimal discountAmount,
    BigDecimal ticketTotal,
    BigDecimal mealTotal,
    BigDecimal fastTrackTotal,
    BigDecimal grandTotal) {

  /** Sum of add-on charges. */
  public BigDecimal addOnTotal() {
    return mealTotal.add(fastTrackTotal);
  }
}
