package com.cen302.eticket.persistence;

import java.nio.file.Path;

/**
 * Thrown when an existing data file cannot be read. The file is left untouched; the
 * caller decides, with the user's consent, whether to set it aside and start fresh.
 */
public class StoreUnreadableException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private final transient Path storageFile;

  /** Creates the exception for the given file and cause. */
  public StoreUnreadableException(Path storageFile, Throwable cause) {
    super("Data file could not be read: " + storageFile, cause);
    this.storageFile = storageFile;
  }

  /** The file that could not be read; it has not been changed. */
  public Path storageFile() {
    return storageFile;
  }
}
