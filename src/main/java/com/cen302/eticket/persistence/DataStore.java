package com.cen302.eticket.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * File-backed store for all application data.
 *
 * <ul>
 *   <li>Writes are atomic: data goes to a temporary file in the same folder, is flushed to
 *       disk and then moved over the old file.
 *   <li>Reads use an allow-list filter, so only the application's own classes can be
 *       deserialized.
 *   <li>An unreadable file is never replaced automatically; a {@link StoreUnreadableException}
 *       is thrown and the file stays as it is.
 *   <li>When an old file needs converting (plain-text passwords), a copy of the original is
 *       kept next to it before the converted data is written.
 * </ul>
 */
public class DataStore {
  private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

  private final Path storageFile;
  private final DataMode mode;
  private final Clock clock;
  private StoreData data;
  private Path migrationBackup;
  private int migratedAccounts;

  /** Opens or creates the store at the given file. */
  public DataStore(Path storageFile, DataMode mode) {
    this(storageFile, mode, Clock.systemDefaultZone());
  }

  /** Opens or creates the store with an explicit clock (used for demo dates and tests). */
  public DataStore(Path storageFile, DataMode mode, Clock clock) {
    this.storageFile = storageFile.toAbsolutePath().normalize();
    this.mode = mode;
    this.clock = clock;
    this.data = load();
  }

  /** Demo store with sample data and the fixed demo accounts. */
  public static DataStore demo(Path storageFile) {
    return new DataStore(storageFile, DataMode.DEMO);
  }

  public StoreData data() {
    return data;
  }

  /** Normal or demo mode. */
  public DataMode mode() {
    return mode;
  }

  /** Clock used for "now"; fixed in tests. */
  public Clock clock() {
    return clock;
  }

  /** Absolute path of the data file. */
  public Path storageFile() {
    return storageFile;
  }

  /** Copy of the original file kept before a format conversion, or null if none was needed. */
  public Path migrationBackup() {
    return migrationBackup;
  }

  /** Number of accounts whose plain-text password was converted when the file was opened. */
  public int migratedAccounts() {
    return migratedAccounts;
  }

  /** Writes the data atomically. */
  public void save() {
    try {
      Path parent = storageFile.getParent();
      Files.createDirectories(parent);
      Path temp = Files.createTempFile(parent, storageFile.getFileName().toString(), ".tmp");
      try {
        try (OutputStream raw = Files.newOutputStream(temp, StandardOpenOption.WRITE);
            ObjectOutputStream out = new ObjectOutputStream(raw)) {
          out.writeObject(data);
        }
        try (FileChannel channel = FileChannel.open(temp, StandardOpenOption.WRITE)) {
          channel.force(true);
        }
        try {
          Files.move(temp, storageFile,
              StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ex) {
          Files.move(temp, storageFile, StandardCopyOption.REPLACE_EXISTING);
        }
      } finally {
        Files.deleteIfExists(temp);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Could not save application data", e);
    }
  }

  /** Replaces all data with the demo data set. Allowed only in demo mode. */
  public void resetToDemoData() {
    if (mode != DataMode.DEMO) {
      throw new IllegalStateException("Sample data can only be restored in demo mode");
    }
    data = DemoDataSeeder.seedData(clock);
    save();
  }

  /**
   * After the user has agreed, moves an unreadable data file aside (it is kept, not deleted)
   * so that a fresh store can be created.
   *
   * @return the path the unreadable file was moved to
   */
  public static Path setAsideUnreadable(Path storageFile) throws IOException {
    Path target = uniqueSibling(storageFile, ".unreadable-");
    Files.move(storageFile, target);
    return target;
  }

  private StoreData load() {
    if (!Files.exists(storageFile)) {
      data = mode == DataMode.DEMO ? DemoDataSeeder.seedData(clock) : new StoreData();
      save();
      return data;
    }
    StoreData loaded = read(storageFile);
    int converted = StoreMigrator.hashLegacyPasswords(loaded);
    data = loaded;
    if (converted > 0) {
      migratedAccounts = converted;
      try {
        migrationBackup = uniqueSibling(storageFile, ".pre-migration-");
        Files.copy(storageFile, migrationBackup, StandardCopyOption.COPY_ATTRIBUTES);
      } catch (IOException e) {
        throw new IllegalStateException(
            "Could not keep a copy of the data file before migration", e);
      }
      save();
    }
    return loaded;
  }

  /** Reads a store file through the allow-list filter. */
  static StoreData read(Path file) {
    try (InputStream raw = Files.newInputStream(file);
        ObjectInputStream in = new ObjectInputStream(raw)) {
      in.setObjectInputFilter(new StoreFilter());
      Object value = in.readObject();
      if (!(value instanceof StoreData storeData)) {
        throw new StoreUnreadableException(file, null);
      }
      return storeData;
    } catch (IOException | ClassNotFoundException | ClassCastException e) {
      throw new StoreUnreadableException(file, e);
    }
  }

  private static Path uniqueSibling(Path file, String marker) {
    String base = file.getFileName() + marker + STAMP.format(LocalDateTime.now());
    Path candidate = file.resolveSibling(base);
    int counter = 2;
    while (Files.exists(candidate)) {
      candidate = file.resolveSibling(base + "-" + counter++);
    }
    return candidate;
  }
}
