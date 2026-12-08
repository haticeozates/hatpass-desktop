package com.cen302.eticket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.service.AuthService;
import com.cen302.eticket.service.ReceiptService;
import com.cen302.eticket.service.ReportService;
import com.cen302.eticket.service.TicketService;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoginKeyboardTest {
  @TempDir Path tempDir;

  private static <T> T find(Container root, Class<T> type) {
    for (Component child : root.getComponents()) {
      if (type.isInstance(child)) {
        return type.cast(child);
      }
      if (child instanceof Container container) {
        T found = find(container, type);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  @Test
  void enterInPasswordFieldSignsIn() throws Exception {
    AtomicInteger logins = new AtomicInteger();
    SwingUtilities.invokeAndWait(
        () -> {
          LoginPanel panel = new LoginPanel(logins::incrementAndGet, () -> {}, () -> {});
          JPasswordField password = find(panel, JPasswordField.class);
          assertNotNull(password);
          password.postActionEvent();
        });
    assertEquals(1, logins.get());
  }

  @Test
  void loginButtonIsTheDefaultButton() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));
    AtomicReference<JButton> defaultButton = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          MainFrame frame =
              new MainFrame(
                  new AuthService(store),
                  TicketService.create(store),
                  new ReportService(TicketService.create(store), tempDir.resolve("reports")),
                  new ReceiptService(tempDir.resolve("receipts")));
          defaultButton.set(frame.getRootPane().getDefaultButton());
          frame.dispose();
        });
    assertNotNull(defaultButton.get());
  }
}
