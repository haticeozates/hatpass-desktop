package com.cen302.eticket.domain.decorator;

import java.math.BigDecimal;

/** Fast Track add-on, charged once per ticket. */
public class FastTrackAddOn extends TicketDecorator {
  public static final BigDecimal UNIT_PRICE = new BigDecimal("100.00");

  public FastTrackAddOn(PurchasableItem wrapped) {
    super(wrapped);
  }

  /** Charge for this add-on alone. */
  public static BigDecimal totalFor(int quantity) {
    return UNIT_PRICE.multiply(BigDecimal.valueOf(quantity));
  }

  @Override
  public String getDescription() {
    return super.getDescription() + " + Fast Track";
  }

  @Override
  public BigDecimal getPrice() {
    return super.getPrice().add(totalFor(getQuantity()));
  }
}
