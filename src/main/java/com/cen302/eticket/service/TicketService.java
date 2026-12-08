package com.cen302.eticket.service;

import com.cen302.eticket.domain.DiscountCode;
import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.domain.decorator.BaseTicketItem;
import com.cen302.eticket.domain.decorator.FastTrackAddOn;
import com.cen302.eticket.domain.decorator.MealAddOn;
import com.cen302.eticket.domain.decorator.PurchasableItem;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.service.observer.StockObserver;
import com.cen302.eticket.service.observer.StockSubject;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Ticket catalog, purchases and reports. Instances for the application are created with
 * {@link #create(DataStore)}, which returns the {@link AdminServiceProxy}, so administrative
 * operations are always checked in the service layer.
 */
public class TicketService implements StockSubject {
  private final DataStore store;
  private final List<StockObserver> observers = new ArrayList<>();

  TicketService(DataStore store) {
    this.store = store;
  }

  /** Service instance for the application: every admin operation is permission checked. */
  public static AdminServiceProxy create(DataStore store) {
    return new AdminServiceProxy(store);
  }

  /** True when the store runs on the demo data set. */
  public boolean isDemoMode() {
    return store.mode() == DataMode.DEMO;
  }

  /** Current time from the store's clock. */
  public LocalDateTime now() {
    return LocalDateTime.now(store.clock());
  }

  /** True when the event has already started or is over. */
  public boolean isPast(EventTicket ticket) {
    return !ticket.getEventTime().isAfter(now());
  }

  /** Active events that have not started yet, earliest first. */
  public List<EventTicket> upcomingTickets(List<EventTicket> tickets) {
    return tickets.stream()
        .filter(ticket -> !isPast(ticket))
        .sorted(Comparator.comparing(EventTicket::getEventTime))
        .toList();
  }

  @Override
  public void attach(StockObserver observer) {
    if (!observers.contains(observer)) {
      observers.add(observer);
    }
  }

  @Override
  public void detach(StockObserver observer) {
    observers.remove(observer);
  }

  @Override
  public void notifyObservers() {
    for (StockObserver observer : observers) {
      observer.onStockChanged();
    }
  }

  public EventTicket createTicket(
      String activityName, String venue, LocalDateTime eventTime, BigDecimal price, int stock) {
    return createTicket(
        activityName,
        venue,
        eventTime,
        price,
        stock,
        "Other",
        price.multiply(BigDecimal.valueOf(1.5)),
        0);
  }

  public EventTicket createTicket(
      String activityName,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock,
      String category,
      BigDecimal vipPrice,
      int vipStock) {
    validateTicket(activityName, venue, eventTime, price, stock, vipPrice, vipStock);
    if (!eventTime.isAfter(now())) {
      throw new IllegalArgumentException(Messages.get("err_date_past"));
    }
    EventTicket ticket =
        new EventTicket(
            store.data().nextTicketId(),
            activityName.trim(),
            venue.trim(),
            eventTime,
            price,
            stock,
            category.trim(),
            vipPrice,
            vipStock);
    store.data().getTickets().add(ticket);
    store.save();
    notifyObservers();
    return ticket;
  }

  public void updateTicket(
      EventTicket ticket,
      String activityName,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock) {
    updateTicket(
        ticket,
        activityName,
        venue,
        eventTime,
        price,
        stock,
        ticket.getCategory(),
        ticket.getVipPrice(),
        ticket.getVipStock());
  }

  public void updateTicket(
      EventTicket ticket,
      String activityName,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock,
      String category,
      BigDecimal vipPrice,
      int vipStock) {
    validateTicket(activityName, venue, eventTime, price, stock, vipPrice, vipStock);
    if (!eventTime.equals(ticket.getEventTime()) && !eventTime.isAfter(now())) {
      throw new IllegalArgumentException(Messages.get("err_date_past"));
    }
    ticket.setActivityName(activityName.trim());
    ticket.setVenue(venue.trim());
    ticket.setEventTime(eventTime);
    ticket.setPrice(price);
    ticket.setStock(stock);
    ticket.setCategory(category.trim());
    ticket.setVipPrice(vipPrice);
    ticket.setVipStock(vipStock);
    store.save();
    notifyObservers();
  }

  public void restockTicket(EventTicket ticket, int additionalStandardStock, int additionalVipStock) {
    if (additionalStandardStock < 0 || additionalVipStock < 0) {
      throw new IllegalArgumentException(Messages.get("err_stock_neg"));
    }
    ticket.setStock(ticket.getStock() + additionalStandardStock);
    ticket.setVipStock(ticket.getVipStock() + additionalVipStock);
    store.save();
    notifyObservers();
  }

  public List<EventTicket> searchTickets(String query) {
    return searchTickets(query, "");
  }

  public List<EventTicket> searchTickets(String query, String category) {
    String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    String normalizedCategory = category == null ? "" : category.trim();

    return store.data().getTickets().stream()
        .filter(EventTicket::isActive)
        .filter(
            ticket ->
                normalizedQuery.isEmpty()
                    || ticket.getActivityName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || ticket.getVenue().toLowerCase(Locale.ROOT).contains(normalizedQuery))
        .filter(
            ticket ->
                normalizedCategory.isEmpty()
                    || normalizedCategory.equalsIgnoreCase("All")
                    || normalizedCategory.equalsIgnoreCase("Hepsi")
                    || ticket.getCategory().equalsIgnoreCase(normalizedCategory))
        .sorted(Comparator.comparing(EventTicket::getEventTime))
        .toList();
  }

  public DiscountCode createPromoCode(String code, BigDecimal percentage) {
    if (code == null || code.trim().length() < 3) {
      throw new IllegalArgumentException(Messages.get("err_promo_short"));
    }
    if (percentage == null
        || percentage.compareTo(BigDecimal.ZERO) <= 0
        || percentage.compareTo(BigDecimal.valueOf(100)) > 0) {
      throw new IllegalArgumentException(Messages.get("err_promo_percent"));
    }
    String upperCode = code.trim().toUpperCase(Locale.ROOT);
    boolean exists =
        store.data().getDiscountCodes().stream().anyMatch(dc -> dc.getCode().equals(upperCode));
    if (exists) {
      throw new IllegalArgumentException(Messages.get("err_promo_exists"));
    }
    DiscountCode discountCode = new DiscountCode(upperCode, percentage);
    store.data().getDiscountCodes().add(discountCode);
    store.save();
    return discountCode;
  }

  public Optional<DiscountCode> findPromoCode(String code) {
    if (code == null) {
      return Optional.empty();
    }
    String upperCode = code.trim().toUpperCase(Locale.ROOT);
    return store.data().getDiscountCodes().stream()
        .filter(DiscountCode::isActive)
        .filter(dc -> dc.getCode().equals(upperCode))
        .findFirst();
  }

  public List<DiscountCode> getPromoCodes() {
    return store.data().getDiscountCodes().stream()
        .sorted(Comparator.comparing(DiscountCode::getCode))
        .toList();
  }

  public void setPromoCodeActive(String code, boolean active) {
    DiscountCode discountCode =
        store.data().getDiscountCodes().stream()
            .filter(dc -> dc.getCode().equalsIgnoreCase(code == null ? "" : code.trim()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(Messages.get("err_invalid_promo")));
    discountCode.setActive(active);
    store.save();
  }

  public void resetDemoData() {
    store.resetToDemoData();
  }

  public TicketOrder buyTicket(User user, EventTicket ticket, int quantity) {
    return buyTicket(user, ticket, quantity, TicketClass.STANDARD, "", false, false);
  }

  public TicketOrder buyTicket(
      User user, EventTicket ticket, int quantity, String ticketClass, String promoCode, boolean withMeal, boolean withFastTrack) {
    TicketClass parsedClass;
    try {
      parsedClass = TicketClass.from(ticketClass);
    } catch (IllegalArgumentException ex) {
      throw new IllegalArgumentException(Messages.get("err_class_invalid"), ex);
    }
    return buyTicket(user, ticket, quantity, parsedClass, promoCode, withMeal, withFastTrack);
  }

  public TicketOrder buyTicket(
      User user, EventTicket ticket, int quantity, TicketClass ticketClass, String promoCode,
      boolean withMeal, boolean withFastTrack) {
    activeUser(user);
    EventTicket stored =
        findTicket(ticket.getId())
            .orElseThrow(() -> new IllegalArgumentException(Messages.get("err_ticket_gone")));
    if (!stored.isActive()) {
      throw new IllegalArgumentException(Messages.get("err_not_avail"));
    }
    if (isPast(stored)) {
      throw new IllegalArgumentException(Messages.get("err_event_past"));
    }
    PriceQuote quote = quote(stored, quantity, ticketClass, promoCode, withMeal, withFastTrack);
    TicketClass safeClass = quote.ticketClass();
    if (availableStock(stored, safeClass) < quantity) {
      throw new IllegalArgumentException(Messages.get("err_no_stock"));
    }

    TicketOrder order =
        new TicketOrder(
            store.data().nextOrderId(),
            user.getId(),
            stored.getId(),
            quantity,
            quote.grandTotal(),
            now(),
            safeClass,
            quote.promoCode(),
            quote.discountAmount());
    order.recordPriceBreakdown(
        quote.unitPrice(), quote.ticketSubtotal(), quote.mealTotal(), quote.fastTrackTotal());

    if (safeClass == TicketClass.VIP) {
      stored.setVipStock(stored.getVipStock() - quantity);
    } else {
      stored.setStock(stored.getStock() - quantity);
    }

    store.data().getOrders().add(order);
    store.save();
    notifyObservers();
    return order;
  }

  /**
   * Calculates the price of a purchase without buying. The discount applies to the ticket
   * subtotal only; meal and fast-track charges are per ticket and are not discounted.
   */
  public PriceQuote quote(
      EventTicket ticket, int quantity, TicketClass ticketClass, String promoCode,
      boolean withMeal, boolean withFastTrack) {
    if (quantity <= 0) {
      throw new IllegalArgumentException(Messages.get("err_qty_zero"));
    }
    TicketClass safeClass = ticketClass == null ? TicketClass.STANDARD : ticketClass;
    PricingResult pricing = pricingStrategyFor(safeClass).calculate(ticket, quantity, promoCode);
    PurchasableItem item = new BaseTicketItem(ticket, safeClass, pricing.total(), quantity);
    if (withMeal) {
      item = new MealAddOn(item);
    }
    if (withFastTrack) {
      item = new FastTrackAddOn(item);
    }
    BigDecimal unitPrice = safeClass == TicketClass.VIP ? ticket.getVipPrice() : ticket.getPrice();
    BigDecimal percentage =
        pricing.appliedPromoCode().isEmpty()
            ? BigDecimal.ZERO
            : findPromoCode(pricing.appliedPromoCode())
                .map(DiscountCode::getDiscountPercentage)
                .orElse(BigDecimal.ZERO);
    return new PriceQuote(
        safeClass,
        quantity,
        unitPrice,
        pricing.subTotal(),
        pricing.appliedPromoCode(),
        percentage,
        pricing.discountAmount(),
        pricing.total(),
        withMeal ? MealAddOn.totalFor(quantity) : BigDecimal.ZERO,
        withFastTrack ? FastTrackAddOn.totalFor(quantity) : BigDecimal.ZERO,
        item.getPrice());
  }

  public void cancelOrder(User user, TicketOrder order) {
    activeUser(user);
    if (order.getUserId() != user.getId()) {
      throw new IllegalArgumentException(Messages.get("err_wrong_user"));
    }
    if (order.getStatus() == OrderStatus.CANCELLED) {
      throw new IllegalArgumentException(Messages.get("err_already_cancelled"));
    }
    EventTicket ticket =
        findTicket(order.getTicketId())
            .orElseThrow(() -> new IllegalArgumentException(Messages.get("err_ticket_gone")));
    if (isPast(ticket)) {
      throw new IllegalArgumentException(Messages.get("err_cancel_past"));
    }

    if (order.getTicketClass() == TicketClass.VIP) {
      ticket.setVipStock(ticket.getVipStock() + order.getQuantity());
    } else {
      ticket.setStock(ticket.getStock() + order.getQuantity());
    }

    order.setStatus(OrderStatus.CANCELLED);
    store.save();
    notifyObservers();
  }

  public List<TicketOrder> ordersFor(User user) {
    return store.data().getOrders().stream()
        .filter(order -> order.getUserId() == user.getId())
        .sorted(Comparator.comparing(TicketOrder::getPurchaseTime).reversed())
        .toList();
  }

  public List<TicketOrder> allOrders() {
    return store.data().getOrders().stream()
        .sorted(Comparator.comparing(TicketOrder::getPurchaseTime).reversed())
        .toList();
  }

  public Optional<EventTicket> findTicket(int ticketId) {
    return store.data().getTickets().stream()
        .filter(ticket -> ticket.getId() == ticketId)
        .findFirst();
  }

  public Optional<User> findUser(int userId) {
    return store.data().getUsers().stream().filter(user -> user.getId() == userId).findFirst();
  }

  public BigDecimal totalActiveSales() {
    return allOrders().stream()
        .filter(order -> order.getStatus() == OrderStatus.ACTIVE)
        .map(TicketOrder::getTotalPrice)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public int totalActiveTicketsSold() {
    return allOrders().stream()
        .filter(order -> order.getStatus() == OrderStatus.ACTIVE)
        .mapToInt(TicketOrder::getQuantity)
        .sum();
  }

  public DashboardStats dashboardStats() {
    List<EventTicket> tickets = searchTickets("");
    int stock = tickets.stream().mapToInt(ticket -> ticket.getStock() + ticket.getVipStock()).sum();
    long lowStockCount =
        tickets.stream()
            .filter(ticket -> isCriticalStock(ticket.getStock()) || isCriticalStock(ticket.getVipStock()))
            .count();
    return new DashboardStats(
        totalActiveSales(), totalActiveTicketsSold(), stock, tickets.size(), lowStockCount);
  }

  public UserStats userStats(User user) {
    List<TicketOrder> orders = ordersFor(user);
    int activeOrders = (int) orders.stream().filter(order -> order.getStatus() == OrderStatus.ACTIVE).count();
    int activeQuantity =
        orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.ACTIVE)
            .mapToInt(TicketOrder::getQuantity)
            .sum();
    BigDecimal activeTotal =
        orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.ACTIVE)
            .map(TicketOrder::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    return new UserStats(activeOrders, activeQuantity, activeTotal);
  }

  public int availableStock(EventTicket ticket, TicketClass ticketClass) {
    return ticketClass == TicketClass.VIP ? ticket.getVipStock() : ticket.getStock();
  }

  public String salesReportCsv() {
    return new ReportService(this).salesReportCsv();
  }

  public boolean isCriticalStock(int stock) {
    return stock > 0 && stock <= 5;
  }

  PricingResult priceWithDiscount(BigDecimal subTotal, String promoCode) {
    if (promoCode == null || promoCode.trim().isEmpty()) {
      return new PricingResult(subTotal, BigDecimal.ZERO, subTotal, "");
    }
    DiscountCode discountCode =
        findPromoCode(promoCode)
            .orElseThrow(() -> new IllegalArgumentException(Messages.get("err_invalid_promo")));
    BigDecimal amount =
        subTotal.multiply(discountCode.getDiscountPercentage())
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            .min(subTotal);
    BigDecimal total = subTotal.subtract(amount);
    return new PricingResult(subTotal, amount, total, discountCode.getCode());
  }

  private User activeUser(User user) {
    if (user == null) {
      throw new SecurityException(Messages.get("err_login_required"));
    }
    return findUser(user.getId())
        .filter(User::isActive)
        .orElseThrow(() -> new SecurityException(Messages.get("err_login_required")));
  }

  private PricingStrategy pricingStrategyFor(TicketClass ticketClass) {
    return ticketClass == TicketClass.VIP
        ? new VipPricingStrategy(this)
        : new StandardPricingStrategy(this);
  }

  private void validateTicket(
      String activityName,
      String venue,
      LocalDateTime eventTime,
      BigDecimal price,
      int stock,
      BigDecimal vipPrice,
      int vipStock) {
    validateTicket(activityName, venue, eventTime, price, stock);
    if (vipPrice == null || vipPrice.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(Messages.get("err_vip_price_zero"));
    }
    if (vipPrice.compareTo(price) < 0) {
      throw new IllegalArgumentException(Messages.get("err_vip_price_low"));
    }
    if (vipStock < 0) {
      throw new IllegalArgumentException(Messages.get("err_stock_neg"));
    }
  }

  private void validateTicket(
      String activityName, String venue, LocalDateTime eventTime, BigDecimal price, int stock) {
    if (activityName == null || activityName.trim().length() < 3) {
      throw new IllegalArgumentException(Messages.get("err_act_short"));
    }
    if (venue == null || venue.trim().length() < 2) {
      throw new IllegalArgumentException(Messages.get("err_ven_short"));
    }
    if (eventTime == null) {
      throw new IllegalArgumentException(Messages.get("err_date_req"));
    }
    if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(Messages.get("err_price_zero"));
    }
    if (stock < 0) {
      throw new IllegalArgumentException(Messages.get("err_stock_neg"));
    }
  }

}
