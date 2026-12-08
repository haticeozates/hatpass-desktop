package com.cen302.eticket.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TicketOrder implements Serializable {
  private static final long serialVersionUID = 1L;

  private final int id;
  private final int userId;
  private final int ticketId;
  private final int quantity;
  private final BigDecimal totalPrice;
  private final LocalDateTime purchaseTime;
  private OrderStatus status;
  private TicketClass ticketClass;
  private String appliedPromoCode;
  private BigDecimal discountAmount;
  /** Price breakdown recorded at purchase time; null for orders from older data files. */
  private BigDecimal unitPrice;
  private BigDecimal ticketSubtotal;
  private BigDecimal mealTotal;
  private BigDecimal fastTrackTotal;

  public TicketOrder(
      int id,
      int userId,
      int ticketId,
      int quantity,
      BigDecimal totalPrice,
      LocalDateTime purchaseTime) {
    this(id, userId, ticketId, quantity, totalPrice, purchaseTime, TicketClass.STANDARD, "", BigDecimal.ZERO);
  }

  public TicketOrder(
      int id,
      int userId,
      int ticketId,
      int quantity,
      BigDecimal totalPrice,
      LocalDateTime purchaseTime,
      TicketClass ticketClass,
      String appliedPromoCode,
      BigDecimal discountAmount) {
    this.id = id;
    this.userId = userId;
    this.ticketId = ticketId;
    this.quantity = quantity;
    this.totalPrice = totalPrice;
    this.purchaseTime = purchaseTime;
    this.ticketClass = ticketClass == null ? TicketClass.STANDARD : ticketClass;
    this.appliedPromoCode = appliedPromoCode == null ? "" : appliedPromoCode;
    this.discountAmount = discountAmount == null ? BigDecimal.ZERO : discountAmount;
    this.status = OrderStatus.ACTIVE;
  }

  public int getId() {
    return id;
  }

  public int getUserId() {
    return userId;
  }

  public int getTicketId() {
    return ticketId;
  }

  public int getQuantity() {
    return quantity;
  }

  public BigDecimal getTotalPrice() {
    return totalPrice;
  }

  public LocalDateTime getPurchaseTime() {
    return purchaseTime;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public void setStatus(OrderStatus status) {
    this.status = status;
  }

  public TicketClass getTicketClass() {
    return ticketClass == null ? TicketClass.STANDARD : ticketClass;
  }

  public String getAppliedPromoCode() {
    return appliedPromoCode == null ? "" : appliedPromoCode;
  }

  public BigDecimal getDiscountAmount() {
    return discountAmount == null ? BigDecimal.ZERO : discountAmount;
  }

  /**
   * Stores how the total was calculated. Called once when the order is created; amounts of
   * existing orders are never recalculated.
   */
  public void recordPriceBreakdown(
      BigDecimal unitPrice, BigDecimal ticketSubtotal, BigDecimal mealTotal,
      BigDecimal fastTrackTotal) {
    if (this.ticketSubtotal != null) {
      throw new IllegalStateException("Price breakdown already recorded");
    }
    this.unitPrice = unitPrice;
    this.ticketSubtotal = ticketSubtotal;
    this.mealTotal = mealTotal;
    this.fastTrackTotal = fastTrackTotal;
  }

  /** True for orders created by this version, which carry the full price breakdown. */
  public boolean hasPriceBreakdown() {
    return ticketSubtotal != null;
  }

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public BigDecimal getTicketSubtotal() {
    return ticketSubtotal;
  }

  public BigDecimal getMealTotal() {
    return mealTotal == null ? BigDecimal.ZERO : mealTotal;
  }

  public BigDecimal getFastTrackTotal() {
    return fastTrackTotal == null ? BigDecimal.ZERO : fastTrackTotal;
  }

  /** Sum of add-on charges, or zero for orders without a recorded breakdown. */
  public BigDecimal getAddOnTotal() {
    return getMealTotal().add(getFastTrackTotal());
  }
}
