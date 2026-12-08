package com.cen302.eticket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PricingAndOrdersTest {
  private static final ZoneId ZONE = ZoneId.systemDefault();
  private static final LocalDate START = LocalDate.of(2031, 3, 10);

  @TempDir Path tempDir;

  private Path storeFile;
  private DataStore store;
  private TicketService service;
  private User user;
  private EventTicket rock;

  private static Clock clockAt(LocalDate day) {
    return Clock.fixed(day.atStartOfDay(ZONE).toInstant(), ZONE);
  }

  private static BigDecimal money(String value) {
    return new BigDecimal(value);
  }

  private static void assertMoney(String expected, BigDecimal actual) {
    assertEquals(
        0, money(expected).compareTo(actual), "expected " + expected + " but was " + actual);
  }

  @BeforeEach
  void setUp() {
    storeFile = tempDir.resolve("ticket-store.ser");
    store = new DataStore(storeFile, DataMode.DEMO, clockAt(START));
    service = new TicketService(store);
    user = new AuthService(store).login("user", "user123").orElseThrow();
    rock = service.searchTickets("Rock Festival").get(0);
  }

  @AfterEach
  void restoreLanguage() {
    Messages.setTurkish(true);
  }

  @Test
  void addOnsAreChargedPerTicket() {
    PriceQuote quote = service.quote(rock, 3, TicketClass.STANDARD, "", true, true);

    assertMoney("450.00", quote.unitPrice());
    assertMoney("1350.00", quote.ticketSubtotal());
    assertMoney("750.00", quote.mealTotal());
    assertMoney("300.00", quote.fastTrackTotal());
    assertMoney("1050.00", quote.addOnTotal());
    assertMoney("2400.00", quote.grandTotal());
  }

  @Test
  void discountAppliesToTicketsOnlyAndFullDiscountIsAllowed() {
    service.createPromoCode("FREE100", money("100"));
    PriceQuote free = service.quote(rock, 2, TicketClass.STANDARD, "free100", true, false);

    assertEquals("FREE100", free.promoCode());
    assertMoney("900.00", free.discountAmount());
    assertMoney("0.00", free.ticketTotal());
    assertMoney("500.00", free.grandTotal());

    PriceQuote partial = service.quote(rock, 2, TicketClass.STANDARD, "SAVE20", true, true);
    assertMoney("180.00", partial.discountAmount());
    assertMoney("720.00", partial.ticketTotal());
    assertMoney("1420.00", partial.grandTotal());
  }

  @Test
  void orderReceiptAndReportMatchThePreview() throws IOException {
    PriceQuote quote = service.quote(rock, 2, TicketClass.VIP, "SAVE20", true, true);
    TicketOrder order = service.buyTicket(user, rock, 2, TicketClass.VIP, "SAVE20", true, true);

    assertEquals(0, quote.grandTotal().compareTo(order.getTotalPrice()));
    assertEquals(0, quote.discountAmount().compareTo(order.getDiscountAmount()));
    assertEquals(0, quote.ticketSubtotal().compareTo(order.getTicketSubtotal()));
    assertEquals(0, quote.addOnTotal().compareTo(order.getAddOnTotal()));
    assertTrue(order.hasPriceBreakdown());

    Messages.setTurkish(false);
    ReceiptService receipts = new ReceiptService(tempDir.resolve("receipts"));
    String text = receipts.receiptText(order, service.findTicket(order.getTicketId()));
    assertTrue(text.contains(order.getTotalPrice().toPlainString()));
    assertTrue(text.contains(order.getTicketSubtotal().toPlainString()));
    assertTrue(text.contains(Messages.get("receipt_meal")));

    String csv = new ReportService(service).salesReportCsv();
    String row =
        csv.lines()
            .filter(line -> line.startsWith(order.getId() + ","))
            .findFirst()
            .orElseThrow();
    assertTrue(row.contains("," + order.getTotalPrice().toPlainString() + ","));
    assertTrue(row.endsWith(order.getTicketSubtotal().toPlainString() + ","
        + order.getAddOnTotal().toPlainString()));
    assertEquals(
        Messages.get("csv_sales_header").split(",").length, row.split(",", -1).length);
  }

  @Test
  void ordersFromOlderFilesAreNotRecalculated() {
    TicketOrder legacy =
        new TicketOrder(
            store.data().nextOrderId(), user.getId(), rock.getId(), 2, money("777.77"),
            LocalDateTime.of(2030, 1, 1, 12, 0), TicketClass.STANDARD, "", BigDecimal.ZERO);
    store.data().getOrders().add(legacy);
    store.save();

    DataStore reopened = new DataStore(storeFile, DataMode.DEMO, clockAt(START));
    TicketOrder loaded =
        reopened.data().getOrders().stream()
            .filter(order -> order.getId() == legacy.getId())
            .findFirst()
            .orElseThrow();
    assertMoney("777.77", loaded.getTotalPrice());
    assertFalse(loaded.hasPriceBreakdown());
    assertNull(loaded.getTicketSubtotal());

    TicketService reopenedService = new TicketService(reopened);
    String csv = new ReportService(reopenedService).salesReportCsv();
    assertTrue(csv.lines().anyMatch(line -> line.startsWith(legacy.getId() + ",")
        && line.contains(",777.77,") && line.endsWith(",,")));
    String receipt = new ReceiptService(tempDir).receiptText(loaded, Optional.of(rock));
    assertTrue(receipt.contains("777.77"));
  }

  @Test
  void pastEventsCannotBeBoughtOrCancelledAndAreNotUpcoming() {
    final int orderId = service.buyTicket(user, rock, 1).getId();

    DataStore later = new DataStore(storeFile, DataMode.DEMO, clockAt(START.plusYears(1)));
    TicketService laterService = new TicketService(later);
    User laterUser = new AuthService(later).login("user", "user123").orElseThrow();
    EventTicket pastRock = laterService.searchTickets("Rock Festival").get(0);
    TicketOrder storedOrder = laterService.ordersFor(laterUser).get(0);

    assertTrue(laterService.isPast(pastRock));
    int stockBefore = pastRock.getStock();
    assertThrows(
        IllegalArgumentException.class, () -> laterService.buyTicket(laterUser, pastRock, 1));
    assertThrows(
        IllegalArgumentException.class, () -> laterService.cancelOrder(laterUser, storedOrder));
    assertEquals(stockBefore, pastRock.getStock());
    assertEquals(OrderStatus.ACTIVE, storedOrder.getStatus());
    assertTrue(laterService.upcomingTickets(laterService.searchTickets("")).isEmpty());
    assertEquals(orderId, storedOrder.getId());

    assertFalse(service.upcomingTickets(service.searchTickets("")).isEmpty());
    assertThrows(
        IllegalArgumentException.class,
        () -> service.createTicket(
            "Old", "Hall", LocalDateTime.of(2031, 3, 1, 10, 0), money("10"), 5, "Concert",
            money("20"), 1));
  }

  @Test
  void stockStaysConsistentAcrossPurchaseFailureAndCancel() {
    int standard = rock.getStock();
    int vip = rock.getVipStock();

    assertThrows(
        IllegalArgumentException.class,
        () -> service.buyTicket(user, rock, vip + 1, TicketClass.VIP, "", false, false));
    assertThrows(IllegalArgumentException.class, () -> service.buyTicket(user, rock, 0));
    assertEquals(standard, rock.getStock());
    assertEquals(vip, rock.getVipStock());

    TicketOrder order = service.buyTicket(user, rock, 2, TicketClass.VIP, "", false, false);
    assertEquals(standard, rock.getStock());
    assertEquals(vip - 2, rock.getVipStock());

    service.cancelOrder(user, order);
    assertEquals(vip, rock.getVipStock());
    assertThrows(IllegalArgumentException.class, () -> service.cancelOrder(user, order));
    assertEquals(vip, rock.getVipStock());

    int orders = store.data().getOrders().size();
    DataStore reopened = new DataStore(storeFile, DataMode.DEMO, clockAt(START));
    assertEquals(orders, reopened.data().getOrders().size());
    EventTicket reloaded = new TicketService(reopened).searchTickets("Rock Festival").get(0);
    assertEquals(vip, reloaded.getVipStock());
  }

  @Test
  void csvCellsCannotStartFormulas() {
    assertEquals("'=SUM(A1)", ReportService.escapeCsv("=SUM(A1)"));
    assertEquals("'+1", ReportService.escapeCsv("+1"));
    assertEquals("'-2", ReportService.escapeCsv("-2"));
    assertEquals("'@x", ReportService.escapeCsv("@x"));
    assertEquals("\"a,b\"", ReportService.escapeCsv("a,b"));
    assertEquals("\"say \"\"hi\"\"\"", ReportService.escapeCsv("say \"hi\""));
    assertEquals("plain", ReportService.escapeCsv("plain"));

    User attacker = new AuthService(store).register("=cmd|calc", "attack-1");
    service.buyTicket(attacker, rock, 1);
    String csv = new ReportService(service).salesReportCsv();
    assertTrue(csv.contains(",'=cmd|calc,"));
    assertFalse(csv.contains(",=cmd"));
  }

  @Test
  void exportsCreateNewFilesWithoutOverwriting() throws IOException {
    service.buyTicket(user, rock, 1);
    ReportService reports = new ReportService(service, tempDir.resolve("reports"));
    Path first = reports.exportSalesReport();
    Path second = reports.exportSalesReport();

    assertFalse(first.equals(second));
    assertTrue(Files.readString(first).startsWith(Messages.get("csv_sales_header")));

    TicketOrder order = service.ordersFor(user).get(0);
    ReceiptService receipts = new ReceiptService(tempDir.resolve("receipts"));
    Path r1 = receipts.saveReceipt(order, Optional.of(rock));
    Path r2 = receipts.saveReceipt(order, Optional.of(rock));
    assertFalse(r1.equals(r2));
    assertTrue(Files.exists(r1));
    try (var files = Files.list(tempDir.resolve("receipts"))) {
      List<Path> listed = files.toList();
      assertEquals(2, listed.size());
    }
  }
}
