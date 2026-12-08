package com.cen302.eticket.domain;

import java.io.Serializable;

/**
 * Application account. Only a salted password hash is kept.
 *
 * <p>The {@code password} field is retained solely so that data files written by
 * earlier versions (which stored plain text) can still be read and converted.
 * It is cleared as soon as the account is migrated.
 */
public class User implements Serializable {
  private static final long serialVersionUID = 1L;

  private final int id;
  private String username;
  /** Legacy plain-text password from old data files; always null after migration. */
  private String password;
  private String passwordHash;
  private final Role role;
  private boolean active;

  /** Creates an account with an already computed password hash. */
  public User(int id, String username, String passwordHash, Role role) {
    this.id = id;
    this.username = username;
    this.passwordHash = passwordHash;
    this.role = role;
    this.active = true;
  }

  public int getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  /** Replaces the stored hash and drops any legacy plain-text value. */
  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
    this.password = null;
  }

  /** True when this account still carries a plain-text password from an old data file. */
  public boolean hasLegacyPassword() {
    return password != null;
  }

  /** Plain-text password from an old data file, used only during migration. */
  public String legacyPassword() {
    return password;
  }

  public Role getRole() {
    return role;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  @Override
  public String toString() {
    return "User[id=" + id + ", username=" + username + ", role=" + role + "]";
  }
}
