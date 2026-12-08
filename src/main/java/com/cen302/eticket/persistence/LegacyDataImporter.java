package com.cen302.eticket.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

/**
 * Finds a data file left by older versions, which saved to {@code data/ticket-store.ser}
 * relative to the start folder, and copies it to the new location. The old file is never
 * moved, changed or deleted, and an existing file at the new location is never replaced.
 */
public final class LegacyDataImporter {
  private LegacyDataImporter() {}

  /** Old-style data file under the given start folder, if present. */
  public static Optional<Path> findLegacyStore(Path startFolder) {
    Path candidate = startFolder.resolve("data").resolve(AppPaths.STORE_FILE).toAbsolutePath();
    return Files.isRegularFile(candidate) ? Optional.of(candidate) : Optional.empty();
  }

  /** Copies the old file to the new store location. Fails if the target already exists. */
  public static void copyToNewLocation(Path legacyFile, Path newStoreFile) throws IOException {
    if (legacyFile.toAbsolutePath().normalize().equals(newStoreFile.toAbsolutePath().normalize())) {
      throw new IOException("Old and new data file are the same file");
    }
    Files.createDirectories(newStoreFile.getParent());
    Files.copy(legacyFile, newStoreFile, StandardCopyOption.COPY_ATTRIBUTES);
  }
}
