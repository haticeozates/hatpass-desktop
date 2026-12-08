package com.cen302.eticket.service;

import static org.junit.jupiter.api.Assumptions.assumeFalse;

import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.ui.MainFrame;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UiSmokeTest {
  @TempDir Path tempDir;

  @Test
  void mainFrameConstructsOnEventDispatchThread() throws Exception {
    assumeFalse(GraphicsEnvironment.isHeadless());
    DataStore store = DataStore.demo(tempDir.resolve("ticket-store.ser"));
    TicketService ticketService = new TicketService(store);
    ReportService reportService = new ReportService(ticketService);
    ReceiptService receiptService = new ReceiptService(tempDir.resolve("receipts"));
    AuthService authService = new AuthService(store);

    SwingUtilities.invokeAndWait(
        () -> {
          MainFrame frame =
              new MainFrame(authService, ticketService, reportService, receiptService);
          frame.dispose();
        });
  }
}
