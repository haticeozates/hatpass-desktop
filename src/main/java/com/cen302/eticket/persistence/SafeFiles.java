package com.cen302.eticket.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** File helpers for exported documents (receipts, reports). */
public final class SafeFiles {
  private SafeFiles() {}

  /**
   * Returns {@code dir/base.ext}, or {@code dir/base-2.ext}, {@code -3} ... if that name is
   * already taken, so an existing file is never overwritten.
   */
  public static Path uniqueFile(Path dir, String base, String extension) {
    Path candidate = dir.resolve(base + extension);
    int counter = 2;
    while (Files.exists(candidate)) {
      candidate = dir.resolve(base + "-" + counter++ + extension);
    }
    return candidate;
  }

  /** Writes text to a temporary file in the same folder and moves it into place. */
  public static void writeAtomically(Path target, String text) throws IOException {
    Files.createDirectories(target.getParent());
    Path temp = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
    try {
      Files.writeString(temp, text, StandardCharsets.UTF_8);
      try {
        Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException ex) {
        Files.move(temp, target);
      }
    } finally {
      Files.deleteIfExists(temp);
    }
  }
}
