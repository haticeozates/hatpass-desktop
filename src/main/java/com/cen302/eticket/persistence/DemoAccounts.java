package com.cen302.eticket.persistence;

import java.util.Locale;
import java.util.Map;

/**
 * Fixed demo credentials. They are created only in {@link DataMode#DEMO} and are refused
 * at login in normal mode, even if an imported old data file still contains them.
 */
public final class DemoAccounts {
  public static final String ADMIN_USERNAME = "admin";
  public static final String ADMIN_PASSWORD = "admin123";
  public static final String USER_USERNAME = "user";
  public static final String USER_PASSWORD = "user123";

  private static final Map<String, String> CREDENTIALS =
      Map.of(ADMIN_USERNAME, ADMIN_PASSWORD, USER_USERNAME, USER_PASSWORD);

  private DemoAccounts() {}

  /** True when the pair is one of the fixed demo credentials. */
  public static boolean isDemoCredential(String username, String password) {
    if (username == null || password == null) {
      return false;
    }
    String expected = CREDENTIALS.get(username.trim().toLowerCase(Locale.ROOT));
    return expected != null && expected.equals(password);
  }

  /** Demo password for a demo username, or null for any other name. */
  public static String demoPasswordFor(String username) {
    return username == null ? null : CREDENTIALS.get(username.trim().toLowerCase(Locale.ROOT));
  }
}
