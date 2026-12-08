package com.cen302.eticket.persistence;

import com.cen302.eticket.domain.User;
import com.cen302.eticket.security.PasswordHasher;

/** Upgrades data read from older files. Never changes event dates or order amounts. */
final class StoreMigrator {
  private StoreMigrator() {}

  /**
   * Replaces plain-text passwords with salted hashes.
   *
   * @return number of accounts converted
   */
  static int hashLegacyPasswords(StoreData data) {
    int converted = 0;
    for (User user : data.getUsers()) {
      if (user.hasLegacyPassword()) {
        String hash = PasswordHasher.isHash(user.getPasswordHash())
            ? user.getPasswordHash()
            : PasswordHasher.hash(user.legacyPassword());
        user.setPasswordHash(hash);
        converted++;
      }
    }
    return converted;
  }
}
