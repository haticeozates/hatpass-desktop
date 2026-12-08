package com.cen302.eticket.domain;

public enum TicketClass {
  STANDARD("standard"),
  VIP("vip");

  private final String messageKey;

  TicketClass(String messageKey) {
    this.messageKey = messageKey;
  }

  public String messageKey() {
    return messageKey;
  }

  public static TicketClass from(String value) {
    if (value == null || value.trim().isEmpty()) {
      return STANDARD;
    }
    return TicketClass.valueOf(value.trim().toUpperCase());
  }
}
