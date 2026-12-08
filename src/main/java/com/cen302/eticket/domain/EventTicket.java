package com.cen302.eticket.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EventTicket implements Serializable {
  private static final long serialVersionUID = 1L;

  private final int id;
  private String activityName;
  private String venue;
  private LocalDateTime eventTime;
  private BigDecimal price;
  private int stock;
  private boolean active;
  private String category;
  private BigDecimal vipPrice;
  private int vipStock;

  public EventTicket(
      int id,
      String activityName,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock) {
    this(id, activityName, venue, eventTime, price, stock, "Other", price.multiply(BigDecimal.valueOf(1.5)), 0);
  }

  public EventTicket(
      int id,
      String activityName,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock,
      String category,
      BigDecimal vipPrice,
      int vipStock) {
    this.id = id;
    this.activityName = activityName;
    this.venue = venue;
    this.eventTime = eventTime;
    this.price = price;
    this.stock = stock;
    this.category = category == null ? "Other" : category;
    this.vipPrice = vipPrice == null ? price.multiply(BigDecimal.valueOf(1.5)) : vipPrice;
    this.vipStock = vipStock;
    this.active = true;
  }

  public int getId() {
    return id;
  }

  public String getActivityName() {
    return activityName;
  }

  public void setActivityName(String activityName) {
    this.activityName = activityName;
  }

  public String getVenue() {
    return venue;
  }

  public void setVenue(String venue) {
    this.venue = venue;
  }

  public LocalDateTime getEventTime() {
    return eventTime;
  }

  public void setEventTime(LocalDateTime eventTime) {
    this.eventTime = eventTime;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public int getStock() {
    return stock;
  }

  public void setStock(int stock) {
    this.stock = stock;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public String getCategory() {
    return category == null ? "Other" : category;
  }

  public void setCategory(String category) {
    this.category = category == null ? "Other" : category;
  }

  public BigDecimal getVipPrice() {
    return vipPrice == null ? price.multiply(BigDecimal.valueOf(1.5)) : vipPrice;
  }

  public void setVipPrice(BigDecimal vipPrice) {
    this.vipPrice = vipPrice;
  }

  public int getVipStock() {
    return vipStock;
  }

  public void setVipStock(int vipStock) {
    this.vipStock = vipStock;
  }
}
