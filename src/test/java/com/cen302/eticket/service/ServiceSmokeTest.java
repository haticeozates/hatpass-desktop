package com.cen302.eticket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.domain.DiscountCode;
import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.persistence.DataStore;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Test;

class ServiceSmokeTest {
  @TempDir Path tempDir;

  private AuthService authService;
  private TicketService ticketService;
  private User user;
  private EventTicket rockFestival;

  @BeforeEach
  void setUp() {
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));
    authService = new AuthService(store);
    ticketService = new TicketService(store);
    user = authService.login("user", "user123").orElseThrow();
    rockFestival = ticketService.searchTickets("Rock").stream().findFirst().orElseThrow();
  }

  @Test
  void seedDataAndCategoryFiltersLoad() {
    assertFalse(authService.login(null, "user123").isPresent());
    assertTrue(ticketService.searchTickets("").size() >= 20);
    assertFalse(ticketService.searchTickets("", "Conference").isEmpty());
    assertFalse(ticketService.searchTickets("", "Workshop").isEmpty());
    assertFalse(ticketService.searchTickets("", "Festival").isEmpty());
  }

  @Test
  void standardPurchaseAndCancellationRestoreStock() {
    int stockBefore = rockFestival.getStock();
    TicketOrder order = ticketService.buyTicket(user, rockFestival, 2, TicketClass.STANDARD, "", false, false);

    assertEquals(stockBefore - 2, rockFestival.getStock());

    ticketService.cancelOrder(user, order);

    assertEquals(stockBefore, rockFestival.getStock());
    assertEquals(OrderStatus.CANCELLED, order.getStatus());
  }

  @Test
  void vipPurchaseWithPromoAndCancellationRestoreStock() {
    int vipStockBefore = rockFestival.getVipStock();
    BigDecimal vipPrice = rockFestival.getVipPrice();

    TicketOrder order =
        ticketService.buyTicket(user, rockFestival, 1, TicketClass.VIP, "SAVE20", false, false);

    assertEquals(vipStockBefore - 1, rockFestival.getVipStock());
    assertEquals(0, vipPrice.multiply(BigDecimal.valueOf(0.80)).compareTo(order.getTotalPrice()));
    assertEquals(TicketClass.VIP, order.getTicketClass());
    assertEquals("SAVE20", order.getAppliedPromoCode());

    ticketService.cancelOrder(user, order);

    assertEquals(vipStockBefore, rockFestival.getVipStock());
    assertEquals(OrderStatus.CANCELLED, order.getStatus());
  }

  @Test
  void accountDeletionCancelsActiveOrdersAndRestoresStock() {
    User temporaryUser = authService.register("viptest" + System.nanoTime(), "pass123");
    int vipStockBefore = rockFestival.getVipStock();
    TicketOrder order = ticketService.buyTicket(temporaryUser, rockFestival, 1, TicketClass.VIP, "", false, false);

    authService.deleteAccount(temporaryUser);

    assertFalse(temporaryUser.isActive());
    assertEquals(vipStockBefore, rockFestival.getVipStock());
    assertEquals(OrderStatus.CANCELLED, order.getStatus());
  }

  @Test
  void invalidTicketClassAndMutablePromoListAreRejected() {
    int promoCount = ticketService.getPromoCodes().size();
    assertThrows(UnsupportedOperationException.class, () -> ticketService.getPromoCodes().clear());

    assertEquals(promoCount, ticketService.getPromoCodes().size());
    assertThrows(
        IllegalArgumentException.class,
        () -> ticketService.buyTicket(user, rockFestival, 1, TicketClass.valueOf("GOLD"), "", false, false));
  }

  @Test
  void promoCodeCanBeDeactivatedAndReactivated() {
    DiscountCode flash = ticketService.createPromoCode("FLASH", BigDecimal.TEN);

    ticketService.setPromoCodeActive(flash.getCode(), false);

    assertFalse(ticketService.findPromoCode("FLASH").isPresent());
    assertThrows(
        IllegalArgumentException.class,
        () -> ticketService.buyTicket(user, rockFestival, 1, TicketClass.STANDARD, "FLASH", false, false));

    ticketService.setPromoCodeActive("FLASH", true);
    TicketOrder order = ticketService.buyTicket(user, rockFestival, 1, TicketClass.STANDARD, "FLASH", false, false);

    assertEquals("FLASH", order.getAppliedPromoCode());
    assertTrue(order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0);
  }

  @Test
  void resetDemoDataClearsRuntimeChangesAndRestoresSeedCatalog() {
    ticketService.createPromoCode("CUSTOM10", BigDecimal.TEN);
    ticketService.buyTicket(user, rockFestival, 1, TicketClass.VIP, "SAVE20", false, false);

    ticketService.resetDemoData();

    assertTrue(ticketService.allOrders().isEmpty());
    assertTrue(ticketService.searchTickets("").size() >= 20);
    assertTrue(ticketService.findPromoCode("SAVE20").isPresent());
    assertFalse(ticketService.findPromoCode("CUSTOM10").isPresent());
  }

  @Test
  void receiptServiceSavesReceiptsUnderConfiguredProjectFolder() throws Exception {
    ReceiptService receiptService = new ReceiptService(tempDir.resolve("data").resolve("receipts"));
    TicketOrder order = ticketService.buyTicket(user, rockFestival, 1, TicketClass.STANDARD, "", false, false);

    Path receipt = receiptService.saveReceipt(order, Optional.of(rockFestival));

    assertTrue(receipt.startsWith(tempDir.resolve("data").resolve("receipts")));
    assertTrue(Files.exists(receipt));
  }

  @Test
  void salesReportContainsActiveAndCancelledOrders() {
    TicketOrder order = ticketService.buyTicket(user, rockFestival, 1);
    ticketService.cancelOrder(user, order);

    String csv = new ReportService(ticketService).salesReportCsv();

    assertTrue(csv.contains("ETK-" + order.getId()));
    assertTrue(csv.contains("CANCELLED"));
  }

  @Test
  void adminServiceProxyProtectsAdministrativeReportsAndReset() {
    DataStore store = DataStore.demo(tempDir.resolve("proxy-ticket-store.ser"));
    AuthService auth = new AuthService(store);
    AdminServiceProxy proxy = new AdminServiceProxy(store);
    User regularUser = auth.login("user", "user123").orElseThrow();
    User admin = auth.login("admin", "admin123").orElseThrow();

    proxy.setCurrentUser(regularUser);

    assertThrows(SecurityException.class, proxy::allOrders);
    assertThrows(SecurityException.class, proxy::dashboardStats);
    assertThrows(SecurityException.class, proxy::salesReportCsv);
    assertThrows(SecurityException.class, proxy::resetDemoData);

    proxy.setCurrentUser(admin);

    assertDoesNotThrow(proxy::allOrders);
    assertDoesNotThrow(proxy::dashboardStats);
    assertDoesNotThrow(proxy::salesReportCsv);
    assertDoesNotThrow(proxy::resetDemoData);
  }
}
