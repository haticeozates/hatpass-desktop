package com.cen302.eticket.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

  @Test
  void hashHasExpectedFormatAndNeverContainsThePassword() {
    String hash = PasswordHasher.hash("s3cret-Pass");

    assertTrue(hash.startsWith("pbkdf2-sha256$" + PasswordHasher.ITERATIONS + "$"));
    assertEquals(4, hash.split("\\$").length);
    assertEquals(16, PasswordHasher.saltLength(hash));
    assertFalse(hash.contains("s3cret-Pass"));
    assertTrue(PasswordHasher.isHash(hash));
  }

  @Test
  void samePasswordGetsDifferentSaltAndBothVerify() {
    String first = PasswordHasher.hash("same-password");
    String second = PasswordHasher.hash("same-password");

    assertNotEquals(first, second);
    assertTrue(PasswordHasher.verify("same-password", first));
    assertTrue(PasswordHasher.verify("same-password", second));
  }

  @Test
  void wrongOrMissingInputIsRejected() {
    String hash = PasswordHasher.hash("right");

    assertFalse(PasswordHasher.verify("wrong", hash));
    assertFalse(PasswordHasher.verify(null, hash));
    assertFalse(PasswordHasher.verify("right", null));
    assertFalse(PasswordHasher.verify("right", "right"));
    assertFalse(PasswordHasher.verify("right", "pbkdf2-sha256$1000$%%%$%%%"));
  }

  @Test
  void weakerHashesAreMarkedForRehash() {
    assertFalse(PasswordHasher.needsRehash(PasswordHasher.hash("x")));
    assertTrue(PasswordHasher.needsRehash("pbkdf2-sha256$1000$AAAAAAAAAAAAAAAAAAAAAA$AAAA"));
    assertTrue(PasswordHasher.needsRehash("plain-text"));
  }
}
