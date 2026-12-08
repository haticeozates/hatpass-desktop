package com.cen302.eticket.domain.decorator;

import java.math.BigDecimal;

/** Meal Package add-on, charged once per ticket. */
public class MealAddOn extends TicketDecorator {
  public static final BigDecimal UNIT_PRICE = new BigDecimal("250.00");

  public MealAddOn(PurchasableItem wrapped) {
    super(wrapped);
  }

  /** Charge for this add-on alone. */
  public static BigDecimal totalFor(int quantity) {
    return UNIT_PRICE.multiply(BigDecimal.valueOf(quantity));
  }

  @Override
  public String getDescription() {
    return super.getDescription() + " + Meal Package";
  }

  @Override
  public BigDecimal getPrice() {
    return super.getPrice().add(totalFor(getQuantity()));
  }
}
