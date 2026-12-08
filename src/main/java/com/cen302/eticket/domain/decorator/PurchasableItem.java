package com.cen302.eticket.domain.decorator;

import java.math.BigDecimal;

/** Something that can be bought; decorators add optional services on top of a ticket. */
public interface PurchasableItem {
  String getDescription();

  BigDecimal getPrice();

  /** Number of tickets the item covers; per-ticket add-ons are charged this many times. */
  int getQuantity();
}
