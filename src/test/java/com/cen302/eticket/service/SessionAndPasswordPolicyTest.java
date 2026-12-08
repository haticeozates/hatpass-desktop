package com.cen302.eticket.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SessionAndPasswordPolicyTest {
  @TempDir Path tempDir;

  @Test
  void newPasswordsInNormalModeNeedTwelveCharacters() {
    AuthService auth = new AuthService(new DataStore(tempDir.resolve("s.ser"), DataMode.NORMAL));
    assertEquals(12, auth.minimumPasswordLength());

    assertThrows(IllegalArgumentException.class, () -> auth.register("ayse", "elevenchars"));
    User user = auth.register("ayse", "twelve-chars");
    assertThrows(
        IllegalArgumentException.class,
        () -> auth.changePassword(user, "twelve-chars", "short-pass1"));
    assertDoesNotThrow(() -> auth.changePassword(user, "twelve-chars", "a-longer-password"));
    assertThrows(
        IllegalArgumentException.class, () -> auth.createInitialAdmin("yonetici", "kisa-sifre"));
  }

  @Test
  void accountsWithOlderShortPasswordsCanStillSignIn() {
    Path file = tempDir.resolve("s.ser");
    DataStore demo = DataStore.demo(file);
    new AuthService(demo).register("eski", "kisa1");

    AuthService normal = new AuthService(new DataStore(file, DataMode.NORMAL));
    assertTrue(normal.login("eski", "kisa1").isPresent());
    assertTrue(normal.signIn("eski", "kisa1").isPresent());
  }

  @Test
  void adminRightsFollowTheVerifiedSession() {
    DataStore store = DataStore.demo(tempDir.resolve("s.ser"));
    AuthService auth = new AuthService(store);
    AdminServiceProxy proxy = TicketService.create(store);

    assertTrue(auth.signIn("admin", "wrong-password").isEmpty());
    AuthSession userSession = auth.signIn("user", "user123").orElseThrow();
    proxy.startSession(userSession);
    assertThrows(SecurityException.class, proxy::allOrders);

    AuthSession adminSession = auth.signIn("admin", "admin123").orElseThrow();
    proxy.startSession(adminSession);
    assertDoesNotThrow(proxy::allOrders);
    assertEquals(Role.ADMIN, adminSession.user().getRole());

    proxy.startSession(null);
    assertThrows(SecurityException.class, proxy::allOrders);
  }

  @Test
  void sessionFromAnotherStoreIsRejected() {
    DataStore first = DataStore.demo(tempDir.resolve("a.ser"));
    DataStore second = DataStore.demo(tempDir.resolve("b.ser"));
    AuthSession foreign = new AuthService(first).signIn("admin", "admin123").orElseThrow();
    AdminServiceProxy proxy = TicketService.create(second);

    assertThrows(SecurityException.class, () -> proxy.startSession(foreign));
    assertThrows(SecurityException.class, proxy::allOrders);
  }

  @Test
  void copiedUserObjectDoesNotGrantAdminRights() {
    DataStore store = DataStore.demo(tempDir.resolve("s.ser"));
    User admin = new AuthService(store).login("admin", "admin123").orElseThrow();
    AdminServiceProxy proxy = TicketService.create(store);

    proxy.setCurrentUser(new User(admin.getId(), admin.getUsername(), null, Role.ADMIN));
    assertThrows(SecurityException.class, proxy::allOrders);

    proxy.setCurrentUser(admin);
    assertDoesNotThrow(proxy::allOrders);
  }

  @Test
  void sessionEndsWhenAccountIsDeactivated() {
    DataStore store = DataStore.demo(tempDir.resolve("s.ser"));
    AuthService auth = new AuthService(store);
    AdminServiceProxy proxy = TicketService.create(store);
    AuthSession session = auth.signIn("admin", "admin123").orElseThrow();
    proxy.startSession(session);

    session.user().setActive(false);

    assertThrows(SecurityException.class, proxy::dashboardStats);
    assertFalse(auth.login("admin", "admin123").isPresent());
  }
}
