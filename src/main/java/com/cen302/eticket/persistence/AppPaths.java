package com.cen302.eticket.persistence;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves where application data lives. The location never depends on the folder the
 * program was started from.
 *
 * <p>Order: system property {@code hatpass.dataDir}, then environment variable
 * {@code HATPASS_DATA_DIR}, then the operating system's per-user application data folder.
 * Demo mode always uses a separate {@code demo} subfolder.
 */
public final class AppPaths {
  public static final String DATA_DIR_PROPERTY = "hatpass.dataDir";
  public static final String DATA_DIR_ENV = "HATPASS_DATA_DIR";
  public static final String STORE_FILE = "ticket-store.ser";

  private AppPaths() {}

  /** Base data folder for the running JVM. */
  public static Path baseDirectory() {
    return baseDirectory(
        System.getProperty(DATA_DIR_PROPERTY),
        System.getenv(),
        System.getProperty("os.name", ""),
        Path.of(System.getProperty("user.home")));
  }

  /** Base data folder computed from explicit inputs (used by tests). */
  public static Path baseDirectory(
      String propertyValue, Map<String, String> env, String osName, Path userHome) {
    String override = propertyValue;
    if (override == null || override.isBlank()) {
      override = env.get(DATA_DIR_ENV);
    }
    if (override != null && !override.isBlank()) {
      Path path = Path.of(override.trim());
      if (!path.isAbsolute()) {
        throw new IllegalArgumentException(
            DATA_DIR_PROPERTY + " / " + DATA_DIR_ENV + " must be an absolute path");
      }
      return path.normalize();
    }
    String os = osName.toLowerCase(Locale.ROOT);
    if (os.contains("mac")) {
      return userHome.resolve("Library").resolve("Application Support").resolve("HatPass");
    }
    if (os.contains("win")) {
      String appData = env.get("APPDATA");
      Path root = appData == null || appData.isBlank()
          ? userHome.resolve("AppData").resolve("Roaming")
          : Path.of(appData);
      return root.resolve("HatPass");
    }
    String xdg = env.get("XDG_DATA_HOME");
    Path root = xdg == null || xdg.isBlank() || !Path.of(xdg).isAbsolute()
        ? userHome.resolve(".local").resolve("share")
        : Path.of(xdg);
    return root.resolve("hatpass");
  }

  /** Data folder for the given mode under a base folder. */
  public static Path dataDirectory(Path base, DataMode mode) {
    return mode == DataMode.DEMO ? base.resolve("demo") : base;
  }

  /** Data file inside a data folder. */
  public static Path storeFile(Path dataDirectory) {
    return dataDirectory.resolve(STORE_FILE);
  }

  /** Folder for saved receipts. */
  public static Path receiptsDirectory(Path dataDirectory) {
    return dataDirectory.resolve("receipts");
  }

  /** Folder for exported sales reports. */
  public static Path reportsDirectory(Path dataDirectory) {
    return dataDirectory.resolve("reports");
  }
}
