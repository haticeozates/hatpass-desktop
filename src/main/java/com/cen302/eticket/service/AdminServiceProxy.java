package com.cen302.eticket.service;

import com.cen302.eticket.domain.DiscountCode;
import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.DataStore;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Protection proxy around {@link TicketService}. It holds the signed-in user of the session
 * and checks, against the stored account rather than the object passed in, that
 *
 * <ul>
 *   <li>administrative operations are run by an active administrator, and
 *   <li>purchases and cancellations are made only for the signed-in user.
 * </ul>
 */
public class AdminServiceProxy extends TicketService {
  private final DataStore store;
  private User currentUser;

  AdminServiceProxy(DataStore store) {
    super(store);
    this.store = store;
  }

  /**
   * Starts the session of a signed-in user; pass null on logout. Only sessions issued by
   * {@link AuthService} for the same data store are accepted.
   */
  public void startSession(AuthSession session) {
    if (session == null) {
      currentUser = null;
      return;
    }
    if (!session.issuedFor(store)) {
      currentUser = null;
      throw new SecurityException(Messages.get("err_login_required"));
    }
    currentUser = session.user();
  }

  /**
   * Sets the signed-in user; pass null on logout. The object must be the stored account
   * returned by sign-in, so a copy with a changed role is not trusted.
   */
  public void setCurrentUser(User user) {
    this.currentUser = user;
  }

  private User sessionUser() {
    if (currentUser == null) {
      throw new SecurityException(Messages.get("err_login_required"));
    }
    return findUser(currentUser.getId())
        .filter(stored -> stored == currentUser)
        .filter(User::isActive)
        .orElseThrow(() -> new SecurityException(Messages.get("err_login_required")));
  }

  private void checkAdminAccess() {
    if (currentUser == null || sessionUser().getRole() != Role.ADMIN) {
      throw new SecurityException(Messages.get("err_admin_required"));
    }
  }

  private void checkSelf(User user) {
    if (user == null || sessionUser().getId() != user.getId()) {
      throw new SecurityException(Messages.get("err_wrong_user"));
    }
  }

  @Override
  public EventTicket createTicket(
      String activityName, String venue, LocalDateTime eventTime, BigDecimal price, int stock,
      String category, BigDecimal vipPrice, int vipStock) {
    checkAdminAccess();
    return super.createTicket(
        activityName, venue, eventTime, price, stock, category, vipPrice, vipStock);
  }

  @Override
  public void updateTicket(
      EventTicket ticket, String activityName, String venue, LocalDateTime eventTime,
      BigDecimal price, int stock, String category, BigDecimal vipPrice, int vipStock) {
    checkAdminAccess();
    super.updateTicket(
        ticket, activityName, venue, eventTime, price, stock, category, vipPrice, vipStock);
  }

  @Override
  public void restockTicket(
      EventTicket ticket, int additionalStandardStock, int additionalVipStock) {
    checkAdminAccess();
    super.restockTicket(ticket, additionalStandardStock, additionalVipStock);
  }

  @Override
  public DiscountCode createPromoCode(String code, BigDecimal percentage) {
    checkAdminAccess();
    return super.createPromoCode(code, percentage);
  }

  @Override
  public void setPromoCodeActive(String code, boolean active) {
    checkAdminAccess();
    super.setPromoCodeActive(code, active);
  }

  @Override
  public void resetDemoData() {
    checkAdminAccess();
    super.resetDemoData();
  }

  @Override
  public List<TicketOrder> allOrders() {
    checkAdminAccess();
    return super.allOrders();
  }

  @Override
  public DashboardStats dashboardStats() {
    checkAdminAccess();
    return super.dashboardStats();
  }

  @Override
  public String salesReportCsv() {
    checkAdminAccess();
    return super.salesReportCsv();
  }

  @Override
  public TicketOrder buyTicket(
      User user, EventTicket ticket, int quantity, TicketClass ticketClass, String promoCode,
      boolean withMeal, boolean withFastTrack) {
    checkSelf(user);
    return super.buyTicket(user, ticket, quantity, ticketClass, promoCode, withMeal, withFastTrack);
  }

  @Override
  public void cancelOrder(User user, TicketOrder order) {
    checkSelf(user);
    super.cancelOrder(user, order);
  }
}
