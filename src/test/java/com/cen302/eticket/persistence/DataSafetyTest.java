package com.cen302.eticket.persistence;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.security.PasswordHasher;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DataSafetyTest {
  private static final ZoneId ZONE = ZoneId.systemDefault();

  @TempDir Path tempDir;

  private static Clock clockAt(LocalDate day) {
    return Clock.fixed(day.atStartOfDay(ZONE).toInstant(), ZONE);
  }

  private static void write(Path file, Object value) throws IOException {
    try (OutputStream raw = Files.newOutputStream(file);
        ObjectOutputStream out = new ObjectOutputStream(raw)) {
      out.writeObject(value);
    }
  }

  private static User legacyUser(int id, String name, String plain, Role role) throws Exception {
    User user = new User(id, name, null, role);
    Field field = User.class.getDeclaredField("password");
    field.setAccessible(true);
    field.set(user, plain);
    return user;
  }

  private static boolean containsAscii(Path file, String text) throws IOException {
    String content = new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
    return content.contains(text);
  }

  private List<String> fileNames() throws IOException {
    try (Stream<Path> files = Files.list(tempDir)) {
      return files.map(path -> path.getFileName().toString()).sorted().toList();
    }
  }

  @Test
  void legacyPlainTextPasswordsAreHashedAndOriginalIsKept() throws Exception {
    Path file = tempDir.resolve("ticket-store.ser");
    StoreData legacy = new StoreData();
    legacy.getUsers().add(legacyUser(legacy.nextUserId(), "ayse", "old-pass-1", Role.ADMIN));
    legacy.getUsers().add(legacyUser(legacy.nextUserId(), "mehmet", "old-pass-2", Role.USER));
    write(file, legacy);
    byte[] original = Files.readAllBytes(file);

    DataStore store = new DataStore(file, DataMode.NORMAL);

    assertEquals(2, store.migratedAccounts());
    assertNotNull(store.migrationBackup());
    assertArrayEquals(original, Files.readAllBytes(store.migrationBackup()));
    for (User user : store.data().getUsers()) {
      assertFalse(user.hasLegacyPassword());
      assertTrue(PasswordHasher.isHash(user.getPasswordHash()));
    }
    String firstHash = store.data().getUsers().get(0).getPasswordHash();
    assertTrue(PasswordHasher.verify("old-pass-1", firstHash));
    assertFalse(containsAscii(file, "old-pass-1"));

    DataStore reopened = new DataStore(file, DataMode.NORMAL);
    assertEquals(0, reopened.migratedAccounts());
    assertNull(reopened.migrationBackup());
  }

  @Test
  void savedFileContainsNoPlainTextPasswordAndNoTempFiles() throws IOException {
    Path file = tempDir.resolve("ticket-store.ser");
    DataStore store = DataStore.demo(file);
    store.save();

    assertFalse(containsAscii(file, DemoAccounts.USER_PASSWORD));
    assertFalse(containsAscii(file, DemoAccounts.ADMIN_PASSWORD));
    assertEquals(List.of("ticket-store.ser"), fileNames());
  }

  @Test
  void disallowedClassInFileIsRejectedAndFileIsNotChanged() throws IOException {
    Path file = tempDir.resolve("ticket-store.ser");
    StoreData data = new StoreData();
    @SuppressWarnings({"unchecked", "rawtypes"})
    List<Object> users = (List) data.getUsers();
    Map<String, String> unexpected = new HashMap<>();
    unexpected.put("k", "v");
    users.add(unexpected);
    write(file, data);
    byte[] original = Files.readAllBytes(file);

    assertThrows(StoreUnreadableException.class, () -> new DataStore(file, DataMode.NORMAL));
    assertArrayEquals(original, Files.readAllBytes(file));
    assertEquals(List.of("ticket-store.ser"), fileNames());
  }

  @Test
  void foreignTopLevelObjectIsRejected() throws IOException {
    Path file = tempDir.resolve("ticket-store.ser");
    write(file, "just a string");

    StoreUnreadableException ex =
        assertThrows(StoreUnreadableException.class, () -> new DataStore(file, DataMode.DEMO));
    assertEquals(file.toAbsolutePath().normalize(), ex.storageFile().toAbsolutePath().normalize());
  }

  @Test
  void normalModeStartsEmptyAndCannotResetToSampleData() {
    DataStore store = new DataStore(tempDir.resolve("ticket-store.ser"), DataMode.NORMAL);

    assertTrue(store.data().getUsers().isEmpty());
    assertTrue(store.data().getTickets().isEmpty());
    assertThrows(IllegalStateException.class, store::resetToDemoData);
  }

  @Test
  void demoDatesAreRelativeToStartDayAndNotMovedOnReload() {
    Path file = tempDir.resolve("ticket-store.ser");
    LocalDate start = LocalDate.of(2031, 3, 10);
    DataStore store = new DataStore(file, DataMode.DEMO, clockAt(start));

    EventTicket rock = rockFestival(store);
    assertEquals(LocalDateTime.of(2031, 3, 17, 20, 0), rock.getEventTime());
    assertTrue(store.data().getTickets().stream()
        .allMatch(ticket -> ticket.getEventTime().toLocalDate().isAfter(start)));

    DataStore later = new DataStore(file, DataMode.DEMO, clockAt(start.plusYears(1)));
    assertEquals(LocalDateTime.of(2031, 3, 17, 20, 0), rockFestival(later).getEventTime());
  }

  private static EventTicket rockFestival(DataStore store) {
    return store.data().getTickets().stream()
        .filter(ticket -> ticket.getActivityName().equals("Rock Festival"))
        .findFirst()
        .orElseThrow();
  }

  @Test
  void dataFolderDoesNotDependOnStartFolder() {
    Path home = Path.of("/Users/example");
    Map<String, String> env = Map.of();

    assertEquals(
        home.resolve("Library/Application Support/HatPass"),
        AppPaths.baseDirectory(null, env, "Mac OS X", home));
    assertEquals(
        home.resolve(".local/share/hatpass"),
        AppPaths.baseDirectory(null, env, "Linux", home));
    assertEquals(
        Path.of("/data/xdg/hatpass"),
        AppPaths.baseDirectory(null, Map.of("XDG_DATA_HOME", "/data/xdg"), "Linux", home));
    assertTrue(AppPaths.baseDirectory(null, env, "Mac OS X", home).isAbsolute());
  }

  @Test
  void dataFolderOverrideMustBeAbsoluteAndDemoUsesSubfolder() {
    Path home = Path.of("/Users/example");

    assertEquals(
        Path.of("/srv/hatpass"),
        AppPaths.baseDirectory("/srv/hatpass", Map.of(), "Mac OS X", home));
    assertEquals(
        Path.of("/env/hatpass"),
        AppPaths.baseDirectory(null, Map.of("HATPASS_DATA_DIR", "/env/hatpass"), "Linux", home));
    assertThrows(
        IllegalArgumentException.class,
        () -> AppPaths.baseDirectory("relative/dir", Map.of(), "Linux", home));

    Path base = Path.of("/srv/hatpass");
    assertEquals(base, AppPaths.dataDirectory(base, DataMode.NORMAL));
    assertEquals(base.resolve("demo"), AppPaths.dataDirectory(base, DataMode.DEMO));
  }

  @Test
  void legacyImportCopiesButNeverReplacesOrChangesFiles() throws IOException {
    Path oldFolder = tempDir.resolve("old-start");
    Path legacy = oldFolder.resolve("data").resolve(AppPaths.STORE_FILE);
    Files.createDirectories(legacy.getParent());
    Files.writeString(legacy, "legacy-bytes");
    Path target = tempDir.resolve("new").resolve(AppPaths.STORE_FILE);

    assertEquals(
        legacy.toAbsolutePath(), LegacyDataImporter.findLegacyStore(oldFolder).orElseThrow());
    LegacyDataImporter.copyToNewLocation(legacy, target);
    assertEquals("legacy-bytes", Files.readString(target));

    Files.writeString(target, "newer-data");
    assertThrows(
        FileAlreadyExistsException.class,
        () -> LegacyDataImporter.copyToNewLocation(legacy, target));
    assertEquals("newer-data", Files.readString(target));
    assertEquals("legacy-bytes", Files.readString(legacy));
    assertTrue(LegacyDataImporter.findLegacyStore(tempDir.resolve("elsewhere")).isEmpty());
  }

  @Test
  void safeFilesNeverOverwriteExistingExports() throws IOException {
    Path first = SafeFiles.uniqueFile(tempDir, "report", ".csv");
    SafeFiles.writeAtomically(first, "one");
    Path second = SafeFiles.uniqueFile(tempDir, "report", ".csv");
    SafeFiles.writeAtomically(second, "two");

    assertFalse(first.equals(second));
    assertEquals("one", Files.readString(first));
    assertEquals("two", Files.readString(second));
  }
}
