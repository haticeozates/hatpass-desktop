package com.cen302.eticket.domain.decorator;

import java.math.BigDecimal;

public abstract class TicketDecorator implements PurchasableItem {
  protected final PurchasableItem wrapped;

  public TicketDecorator(PurchasableItem wrapped) {
    this.wrapped = wrapped;
  }

  @Override
  public String getDescription() {
    return wrapped.getDescription();
  }

  @Override
  public BigDecimal getPrice() {
    return wrapped.getPrice();
  }

  @Override
  public int getQuantity() {
    return wrapped.getQuantity();
  }
}
