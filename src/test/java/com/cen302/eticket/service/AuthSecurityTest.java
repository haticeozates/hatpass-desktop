package com.cen302.eticket.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuthSecurityTest {
  @TempDir Path tempDir;

  @Test
  void demoAccountsWorkOnlyInDemoMode() {
    Path file = tempDir.resolve("ticket-store.ser");
    AuthService demo = new AuthService(DataStore.demo(file));
    assertTrue(demo.login("admin", "admin123").isPresent());
    assertFalse(demo.needsAdminSetup());

    // The same file opened in normal mode, e.g. after an import.
    AuthService normal = new AuthService(new DataStore(file, DataMode.NORMAL));
    assertFalse(normal.login("admin", "admin123").isPresent());
    assertFalse(normal.login("user", "user123").isPresent());
    assertTrue(normal.needsAdminSetup());
  }

  @Test
  void firstAdministratorIsCreatedOnlyWhenNeeded() {
    AuthService auth = new AuthService(new DataStore(tempDir.resolve("s.ser"), DataMode.NORMAL));
    assertTrue(auth.needsAdminSetup());
    assertThrows(
        IllegalArgumentException.class, () -> auth.createInitialAdmin("admin", "admin123"));

    User admin = auth.createInitialAdmin("Yonetici", "Uzun-Sifre-42");

    assertTrue(admin.getRole() == Role.ADMIN);
    assertFalse(auth.needsAdminSetup());
    assertTrue(auth.login("yonetici", "Uzun-Sifre-42").isPresent());
    assertThrows(SecurityException.class, () -> auth.createInitialAdmin("ikinci", "Baska-Sifre-1"));
  }

  @Test
  void importedDemoAdminMustChooseNewPassword() {
    Path file = tempDir.resolve("ticket-store.ser");
    DataStore.demo(file);
    AuthService normal = new AuthService(new DataStore(file, DataMode.NORMAL));

    normal.createInitialAdmin("admin", "Yeni-Guclu-Sifre");

    assertTrue(normal.login("admin", "Yeni-Guclu-Sifre").isPresent());
    assertFalse(normal.login("admin", "admin123").isPresent());
    assertFalse(normal.needsAdminSetup());
  }

  @Test
  void demoPasswordsCannotBeChosenOutsideDemoMode() {
    AuthService auth = new AuthService(new DataStore(tempDir.resolve("s.ser"), DataMode.NORMAL));
    assertThrows(IllegalArgumentException.class, () -> auth.register("user", "user123"));

    User user = auth.register("ali", "ali-uzun-sifre");
    assertThrows(IllegalArgumentException.class, () -> auth.changePassword(user, "wrong", "abcd"));
    assertDoesNotThrow(() -> auth.changePassword(user, "ali-uzun-sifre", "yeni-uzun-sifre"));
    assertTrue(auth.login("ali", "yeni-uzun-sifre").isPresent());
    assertFalse(auth.login("ali", "ali-uzun-sifre").isPresent());
  }

  @Test
  void userTextNeverRevealsPasswordOrHash() {
    AuthService auth = new AuthService(new DataStore(tempDir.resolve("s.ser"), DataMode.NORMAL));
    User user = auth.register("veli", "gizli-deger-123");

    assertFalse(user.toString().contains("gizli-deger-123"));
    assertFalse(user.toString().contains(user.getPasswordHash()));
  }

  @Test
  void proxyChecksStoredAccountForAdminOperations() {
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));
    AuthService auth = new AuthService(store);
    AdminServiceProxy proxy = TicketService.create(store);
    User user = auth.login("user", "user123").orElseThrow();
    LocalDateTime future = LocalDateTime.now().plusDays(30);

    assertThrows(SecurityException.class, proxy::allOrders);

    proxy.setCurrentUser(user);
    assertThrows(
        SecurityException.class,
        () -> proxy.createTicket(
            "X", "Y", future, BigDecimal.TEN, 5, "Concert", BigDecimal.TEN, 1));
    assertThrows(SecurityException.class, () -> proxy.createPromoCode("FREE", BigDecimal.TEN));

    User admin = auth.login("admin", "admin123").orElseThrow();
    proxy.setCurrentUser(admin);
    assertDoesNotThrow(proxy::allOrders);
    admin.setActive(false);
    assertThrows(SecurityException.class, proxy::allOrders);
    admin.setActive(true);

    // A forged object claiming admin rights with the user's id is not trusted.
    proxy.setCurrentUser(new User(user.getId(), "user", null, Role.ADMIN));
    assertThrows(SecurityException.class, proxy::allOrders);

    proxy.setCurrentUser(null);
    assertThrows(SecurityException.class, proxy::dashboardStats);
  }

  @Test
  void proxyAllowsPurchasesOnlyForSignedInUser() {
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));
    AuthService auth = new AuthService(store);
    AdminServiceProxy proxy = TicketService.create(store);
    User admin = auth.login("admin", "admin123").orElseThrow();
    User user = auth.login("user", "user123").orElseThrow();
    EventTicket ticket = proxy.searchTickets("Rock").get(0);

    assertThrows(
        SecurityException.class,
        () -> proxy.buyTicket(user, ticket, 1, TicketClass.STANDARD, "", false, false));

    proxy.setCurrentUser(admin);
    assertThrows(
        SecurityException.class,
        () -> proxy.buyTicket(user, ticket, 1, TicketClass.STANDARD, "", false, false));

    proxy.setCurrentUser(user);
    TicketOrder order = proxy.buyTicket(user, ticket, 1, TicketClass.STANDARD, "", false, false);
    proxy.setCurrentUser(admin);
    assertThrows(SecurityException.class, () -> proxy.cancelOrder(user, order));
    proxy.setCurrentUser(user);
    assertDoesNotThrow(() -> proxy.cancelOrder(user, order));
  }

  @Test
  void deactivatedUserCannotBuy() {
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));
    TicketService service = new TicketService(store);
    User user = new AuthService(store).login("user", "user123").orElseThrow();
    EventTicket ticket = service.searchTickets("Rock").get(0);
    user.setActive(false);

    assertThrows(SecurityException.class, () -> service.buyTicket(user, ticket, 1));
  }
}
