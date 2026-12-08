package com.cen302.eticket.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Locale;

public class DiscountCode implements Serializable {
  private static final long serialVersionUID = 1L;

  private final String code;
  private final BigDecimal discountPercentage;
  private boolean active;

  public DiscountCode(String code, BigDecimal discountPercentage) {
    this.code = code.trim().toUpperCase(Locale.ROOT);
    this.discountPercentage = discountPercentage;
    this.active = true;
  }

  public String getCode() {
    return code;
  }

  public BigDecimal getDiscountPercentage() {
    return discountPercentage;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
