package com.cen302.eticket.service;

import com.cen302.eticket.domain.User;
import com.cen302.eticket.persistence.DataStore;

/**
 * Proof of a successful sign-in. Only {@link AuthService} can create one, so a session
 * cannot be made up from a {@link User} object alone.
 */
public final class AuthSession {
  private final DataStore store;
  private final User user;

  AuthSession(DataStore store, User user) {
    this.store = store;
    this.user = user;
  }

  /** The signed-in account. */
  public User user() {
    return user;
  }

  boolean issuedFor(DataStore candidate) {
    return store == candidate;
  }

  @Override
  public String toString() {
    return "AuthSession[user=" + user.getUsername() + "]";
  }
}
