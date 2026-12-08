package com.cen302.eticket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.service.AdminServiceProxy;
import com.cen302.eticket.service.AuthService;
import com.cen302.eticket.service.ReceiptService;
import com.cen302.eticket.service.ReportService;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.AppShellPanel.Section;
import com.cen302.eticket.ui.AppShellPanel.ShellActions;
import com.cen302.eticket.ui.admin.AdminPanel;
import com.cen302.eticket.ui.table.StatusTone;
import com.cen302.eticket.ui.user.EventCard;
import com.cen302.eticket.ui.user.PurchasePanel;
import com.cen302.eticket.ui.user.UserPanel;
import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Structure of the redesigned workspaces, checked without opening a window. */
class WorkspaceLayoutTest {
  private static final ShellActions NO_ACTIONS =
      new ShellActions() {
        @Override
        public void toggleLanguage() {
          // not needed in these tests
        }

        @Override
        public void changePassword() {
          // not needed in these tests
        }

        @Override
        public void deleteAccount() {
          // not needed in these tests
        }

        @Override
        public void logout() {
          // not needed in these tests
        }
      };

  @TempDir Path tempDir;

  @Test
  void userWorkspaceHasEventsTicketsAndAccountSections() throws Exception {
    TicketService service = TicketService.create(DataStore.demo(tempDir.resolve("s.ser")));
    List<String> ids =
        onEdt(
            () -> {
              UserPanel panel =
                  new UserPanel(
                      service, new ReceiptService(tempDir.resolve("r")), new JPanel(), NO_ACTIONS);
              List<String> result = panel.sections().stream().map(Section::id).toList();
              panel.detach();
              return result;
            });
    assertEquals(List.of(UserPanel.EVENTS, UserPanel.MY_TICKETS, UserPanel.ACCOUNT), ids);
  }

  @Test
  void adminSectionsAreSeparateAndResetLivesOnlyInSettings() throws Exception {
    TicketService service = adminService(DataStore.demo(tempDir.resolve("s.ser")), "admin123");
    List<Section> sections = onEdt(() -> adminSections(service));

    assertEquals(
        List.of(
            AdminPanel.OVERVIEW,
            AdminPanel.EVENTS,
            AdminPanel.COUPONS,
            AdminPanel.SALES,
            AdminPanel.SETTINGS),
        sections.stream().map(Section::id).toList());
    for (Section section : sections) {
      boolean hasReset = find(section.component(), "reset-demo").isPresent();
      assertEquals(AdminPanel.SETTINGS.equals(section.id()), hasReset, section.id());
    }
  }

  @Test
  void resetButtonIsNotOfferedOutsideDemoMode() throws Exception {
    DataStore normal = new DataStore(tempDir.resolve("n.ser"), DataMode.NORMAL);
    new AuthService(normal).createInitialAdmin("yonetici", "uzun-bir-parola-1");
    TicketService service = adminService(normal, null);
    List<Section> sections = onEdt(() -> adminSections(service));
    assertTrue(sections.stream().noneMatch(s -> find(s.component(), "reset-demo").isPresent()));
  }

  @Test
  void eventCardsLabelPastAndSoldOutEvents() throws Exception {
    DataStore store = DataStore.demo(tempDir.resolve("s.ser"));
    TicketService service = TicketService.create(store);
    EventTicket past =
        new EventTicket(
            store.data().nextTicketId(), "Old Show", "Hall", LocalDateTime.now().minusDays(3),
            new BigDecimal("100.00"), 10, "Concert", new BigDecimal("200.00"), 5);
    EventTicket soldOut = store.data().getTickets().get(0);
    soldOut.setStock(0);
    soldOut.setVipStock(0);

    StatusTone pastTone =
        onEdt(() -> new EventCard(past, service.isPast(past), () -> {}).status().tone());
    StatusTone soldOutTone =
        onEdt(() -> new EventCard(soldOut, service.isPast(soldOut), () -> {}).status().tone());

    assertEquals(StatusTone.MUTED, pastTone);
    assertEquals(StatusTone.DANGER, soldOutTone);
  }

  @Test
  void lowStockBadgeIsShortAndKeepsDetailsInTooltip() throws Exception {
    DataStore store = DataStore.demo(tempDir.resolve("s.ser"));
    EventTicket ticket = store.data().getTickets().get(0);
    ticket.setStock(3);
    ticket.setVipStock(1);
    EventCard card = onEdt(() -> new EventCard(ticket, false, () -> {}));

    assertEquals(StatusTone.WARNING, card.status().tone());
    assertEquals(com.cen302.eticket.i18n.Messages.get("low_stock_chip"), card.chipText());
    assertTrue(card.getToolTipText().contains(card.status().text()));
  }

  @Test
  void purchasePanelShowsServiceQuoteAndPaymentNote() throws Exception {
    TicketService service = TicketService.create(DataStore.demo(tempDir.resolve("s.ser")));
    EventTicket ticket =
        service.searchTickets("", "").stream()
            .filter(t -> !service.isPast(t) && t.getStock() > 0)
            .findFirst()
            .orElseThrow();
    String expected =
        service.quote(ticket, 1, TicketClass.STANDARD, "", false, false)
                .grandTotal()
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString()
            + " TL";

    AtomicReference<Boolean> hasNote = new AtomicReference<>(false);
    String shown =
        onEdt(
            () -> {
              PurchasePanel panel = new PurchasePanel(service, request -> {});
              panel.show(ticket);
              hasNote.set(find(panel, "no-payment-note").isPresent());
              return panel.totalText();
            });

    assertEquals(expected, shown);
    assertTrue(hasNote.get());
  }

  @Test
  void theOldCoverImageIsNoLongerBundled() {
    // The login illustration is drawn in code; the old photo is gone from the sources.
    assertFalse(java.nio.file.Files.exists(
        Path.of("src", "main", "resources", "images", "login_cover.png")));
    assertTrue(java.nio.file.Files.exists(
        Path.of("src", "main", "java", "com", "cen302", "eticket", "ui", "component",
            "EventArt.java")));
  }

  private static TicketService adminService(DataStore store, String demoPassword) {
    AdminServiceProxy proxy = TicketService.create(store);
    String user = demoPassword == null ? "yonetici" : "admin";
    String password = demoPassword == null ? "uzun-bir-parola-1" : demoPassword;
    proxy.startSession(new AuthService(store).signIn(user, password).orElseThrow());
    return proxy;
  }

  private List<Section> adminSections(TicketService service) {
    AdminPanel panel =
        new AdminPanel(
            service, new ReportService(service, tempDir.resolve("reports")), new JPanel(),
            NO_ACTIONS);
    return panel.sections();
  }

  private static Optional<Component> find(Component root, String name) {
    if (name.equals(root.getName())) {
      return Optional.of(root);
    }
    if (root instanceof Container container) {
      for (Component child : container.getComponents()) {
        Optional<Component> match = find(child, name);
        if (match.isPresent()) {
          return match;
        }
      }
    }
    return Optional.empty();
  }

  private static <T> T onEdt(java.util.concurrent.Callable<T> task) throws Exception {
    AtomicReference<T> result = new AtomicReference<>();
    AtomicReference<Exception> error = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          try {
            result.set(task.call());
          } catch (Exception ex) {
            error.set(ex);
          }
        });
    if (error.get() != null) {
      throw error.get();
    }
    return result.get();
  }
}
