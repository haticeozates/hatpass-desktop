package com.cen302.eticket.service;

import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.persistence.DemoAccounts;
import com.cen302.eticket.security.PasswordHasher;
import java.util.Locale;
import java.util.Optional;

/**
 * Accounts and sign-in. Passwords are checked against salted PBKDF2 hashes and are never
 * stored, logged or included in exception messages.
 */
public class AuthService {
  /** Hash used to spend the same work when a username does not exist. */
  private static final String DUMMY_HASH = PasswordHasher.hash("timing-equaliser");

  /** Minimum length for passwords chosen in normal mode. */
  public static final int MIN_PASSWORD_LENGTH = 12;

  /** Minimum length in demo mode, which only holds sample data. */
  public static final int MIN_DEMO_PASSWORD_LENGTH = 4;

  private final DataStore store;

  public AuthService(DataStore store) {
    this.store = store;
  }

  /** Signs in and returns a session that the ticket service accepts. */
  public Optional<AuthSession> signIn(String username, String password) {
    return login(username, password).map(user -> new AuthSession(store, user));
  }

  /** Minimum password length for new passwords in the current mode. */
  public int minimumPasswordLength() {
    return store.mode() == DataMode.DEMO ? MIN_DEMO_PASSWORD_LENGTH : MIN_PASSWORD_LENGTH;
  }

  /**
   * Returns the account for valid credentials, otherwise empty. Existing accounts can sign
   * in with shorter passwords chosen under earlier rules.
   */
  public Optional<User> login(String username, String password) {
    if (username == null || password == null) {
      return Optional.empty();
    }
    Optional<User> match =
        store.data().getUsers().stream()
            .filter(User::isActive)
            .filter(user -> user.getUsername().equalsIgnoreCase(username.trim()))
            .findFirst();
    if (match.isEmpty()) {
      PasswordHasher.verify(password, DUMMY_HASH);
      return Optional.empty();
    }
    User user = match.get();
    if (!PasswordHasher.verify(password, user.getPasswordHash())) {
      return Optional.empty();
    }
    if (store.mode() != DataMode.DEMO
        && DemoAccounts.isDemoCredential(user.getUsername(), password)) {
      return Optional.empty();
    }
    if (PasswordHasher.needsRehash(user.getPasswordHash())) {
      user.setPasswordHash(PasswordHasher.hash(password));
      store.save();
    }
    return Optional.of(user);
  }

  /** Creates a regular user account. */
  public User register(String username, String password) {
    validateCredentials(username, password);
    String normalized = username.trim().toLowerCase(Locale.ROOT);
    rejectDemoCredentialOutsideDemo(normalized, password);
    boolean exists =
        store.data().getUsers().stream()
            .anyMatch(user -> user.getUsername().equalsIgnoreCase(normalized));
    if (exists) {
      throw new IllegalArgumentException(Messages.get("err_user_exists"));
    }
    User user =
        new User(store.data().nextUserId(), normalized, PasswordHasher.hash(password), Role.USER);
    store.data().getUsers().add(user);
    store.save();
    return user;
  }

  /** Changes the password after checking the current one. */
  public void changePassword(User user, String currentPassword, String newPassword) {
    if (!PasswordHasher.verify(currentPassword, user.getPasswordHash())) {
      throw new IllegalArgumentException(Messages.get("err_pwd_incorrect"));
    }
    checkPasswordLength(newPassword);
    rejectDemoCredentialOutsideDemo(user.getUsername(), newPassword);
    user.setPasswordHash(PasswordHasher.hash(newPassword));
    store.save();
  }

  /**
   * True when no administrator can sign in: there is no active admin, or the only admins
   * still use a fixed demo password outside demo mode.
   */
  public boolean needsAdminSetup() {
    if (store.mode() == DataMode.DEMO) {
      return false;
    }
    return store.data().getUsers().stream()
        .filter(User::isActive)
        .filter(user -> user.getRole() == Role.ADMIN)
        .allMatch(this::usesDemoPassword);
  }

  /**
   * Creates the first administrator in normal mode. If the name belongs to an imported
   * admin account that still has the demo password, that account gets the new password.
   */
  public User createInitialAdmin(String username, String password) {
    if (!needsAdminSetup()) {
      throw new SecurityException(Messages.get("err_admin_required"));
    }
    validateCredentials(username, password);
    String normalized = username.trim().toLowerCase(Locale.ROOT);
    rejectDemoCredentialOutsideDemo(normalized, password);
    Optional<User> existing =
        store.data().getUsers().stream()
            .filter(user -> user.getUsername().equalsIgnoreCase(normalized))
            .findFirst();
    if (existing.isPresent()) {
      User user = existing.get();
      if (user.getRole() != Role.ADMIN || !user.isActive() || !usesDemoPassword(user)) {
        throw new IllegalArgumentException(Messages.get("err_user_exists"));
      }
      user.setPasswordHash(PasswordHasher.hash(password));
      store.save();
      return user;
    }
    User admin =
        new User(store.data().nextUserId(), normalized, PasswordHasher.hash(password), Role.ADMIN);
    store.data().getUsers().add(admin);
    store.save();
    return admin;
  }

  /** Deactivates a regular account and cancels its active orders. */
  public void deleteAccount(User user) {
    if (user.getRole() == Role.ADMIN) {
      throw new IllegalArgumentException(Messages.get("err_admin_del"));
    }
    user.setActive(false);
    store.data().getOrders().stream()
        .filter(order -> order.getUserId() == user.getId())
        .filter(order -> order.getStatus() == OrderStatus.ACTIVE)
        .forEach(
            order -> {
              store.data().getTickets().stream()
                  .filter(ticket -> ticket.getId() == order.getTicketId())
                  .findFirst()
                  .ifPresent(
                      ticket -> {
                        if (order.getTicketClass() == TicketClass.VIP) {
                          ticket.setVipStock(ticket.getVipStock() + order.getQuantity());
                        } else {
                          ticket.setStock(ticket.getStock() + order.getQuantity());
                        }
                      });
              order.setStatus(OrderStatus.CANCELLED);
            });
    store.save();
  }

  private boolean usesDemoPassword(User user) {
    String demoPassword = DemoAccounts.demoPasswordFor(user.getUsername());
    return demoPassword != null && PasswordHasher.verify(demoPassword, user.getPasswordHash());
  }

  private void rejectDemoCredentialOutsideDemo(String username, String password) {
    if (store.mode() != DataMode.DEMO && DemoAccounts.isDemoCredential(username, password)) {
      throw new IllegalArgumentException(Messages.get("err_demo_credential"));
    }
  }

  private void validateCredentials(String username, String password) {
    if (username == null || username.trim().length() < 3) {
      throw new IllegalArgumentException(Messages.get("err_user_short"));
    }
    checkPasswordLength(password);
  }

  private void checkPasswordLength(String password) {
    int minimum = minimumPasswordLength();
    if (password == null || password.length() < minimum) {
      throw new IllegalArgumentException(Messages.get("err_pwd_min", minimum));
    }
  }
}
