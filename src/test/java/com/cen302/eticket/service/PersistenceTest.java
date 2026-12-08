package com.cen302.eticket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.persistence.StoreUnreadableException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistenceTest {
  @TempDir Path tempDir;

  @Test
  void newStoreSeedsDemoData() {
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));

    assertTrue(store.data().getUsers().size() >= 2);
    assertTrue(store.data().getTickets().size() >= 20);
    assertTrue(store.data().getDiscountCodes().size() >= 3);
  }

  /**
   * Phase 2 deliberately changed this behaviour: an unreadable file is no longer renamed and
   * replaced automatically. It stays untouched until the user agrees to set it aside.
   */
  @Test
  void corruptStoreIsKeptUntouchedUntilUserSetsItAside() throws IOException {
    Path storeFile = tempDir.resolve("ticket-store.ser");
    Files.writeString(storeFile, "not serialized data");

    assertThrows(StoreUnreadableException.class, () -> DataStore.demo(storeFile));
    assertEquals("not serialized data", Files.readString(storeFile));
    try (Stream<Path> files = Files.list(tempDir)) {
      assertEquals(1, files.count());
    }

    Path kept = DataStore.setAsideUnreadable(storeFile);
    assertEquals("not serialized data", Files.readString(kept));
    assertTrue(kept.getFileName().toString().startsWith("ticket-store.ser.unreadable-"));

    DataStore store = DataStore.demo(storeFile);
    assertTrue(store.data().getTickets().size() >= 20);
    assertEquals("not serialized data", Files.readString(kept));
  }
}
