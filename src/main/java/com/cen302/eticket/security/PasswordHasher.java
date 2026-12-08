package com.cen302.eticket.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing with the JDK's own PBKDF2 implementation (PBKDF2WithHmacSHA256).
 *
 * <p>Each hash carries its own random salt and iteration count in the form
 * {@code pbkdf2-sha256$iterations$salt$hash} (Base64 without padding), so the
 * iteration count can be raised later without breaking existing accounts.
 */
public final class PasswordHasher {
  /** Iteration count used for new hashes. */
  public static final int ITERATIONS = 310_000;

  private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
  private static final String PREFIX = "pbkdf2-sha256";
  private static final int SALT_BYTES = 16;
  private static final int KEY_BITS = 256;
  private static final SecureRandom RANDOM = new SecureRandom();
  private static final Base64.Encoder ENCODER = Base64.getEncoder().withoutPadding();
  private static final Base64.Decoder DECODER = Base64.getDecoder();

  private PasswordHasher() {}

  /** Returns a new salted hash for the password. */
  public static String hash(String password) {
    byte[] salt = new byte[SALT_BYTES];
    RANDOM.nextBytes(salt);
    byte[] derived = derive(password, salt, ITERATIONS);
    return PREFIX + "$" + ITERATIONS + "$" + ENCODER.encodeToString(salt) + "$"
        + ENCODER.encodeToString(derived);
  }

  /** Checks the password against a stored hash in constant time. */
  public static boolean verify(String password, String storedHash) {
    if (password == null || !isHash(storedHash)) {
      return false;
    }
    String[] parts = storedHash.split("\\$");
    try {
      int iterations = Integer.parseInt(parts[1]);
      byte[] salt = DECODER.decode(parts[2]);
      byte[] expected = DECODER.decode(parts[3]);
      byte[] actual = derive(password, salt, iterations);
      return MessageDigest.isEqual(expected, actual);
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  /** True when the stored value has the expected hash format. */
  public static boolean isHash(String value) {
    if (value == null) {
      return false;
    }
    String[] parts = value.split("\\$");
    return parts.length == 4 && PREFIX.equals(parts[0]) && parts[1].matches("\\d{1,9}");
  }

  /** True when a valid hash uses fewer iterations than the current setting. */
  public static boolean needsRehash(String storedHash) {
    if (!isHash(storedHash)) {
      return true;
    }
    return Integer.parseInt(storedHash.split("\\$")[1]) < ITERATIONS;
  }

  private static byte[] derive(String password, byte[] salt, int iterations) {
    char[] chars = password.toCharArray();
    PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, KEY_BITS);
    try {
      return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("PBKDF2 is not available in this JDK", ex);
    } finally {
      spec.clearPassword();
      Arrays.fill(chars, '\0');
    }
  }

  /** Byte length helper kept for tests that check the salt size. */
  static int saltLength(String storedHash) {
    return DECODER.decode(storedHash.split("\\$")[2].getBytes(StandardCharsets.US_ASCII)).length;
  }
}
