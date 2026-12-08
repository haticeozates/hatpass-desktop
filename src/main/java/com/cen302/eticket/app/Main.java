package com.cen302.eticket.app;

import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.AppPaths;
import com.cen302.eticket.persistence.DataMode;
import com.cen302.eticket.persistence.DataStore;
import com.cen302.eticket.persistence.LegacyDataImporter;
import com.cen302.eticket.persistence.StoreUnreadableException;
import com.cen302.eticket.service.AdminServiceProxy;
import com.cen302.eticket.service.AuthService;
import com.cen302.eticket.service.ReceiptService;
import com.cen302.eticket.service.ReportService;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.MainFrame;
import com.cen302.eticket.ui.component.UiTheme;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts HatPass.
 *
 * <p>Run with {@code --demo} (or {@code -Dhatpass.demo=true}) for the demo data set with the
 * fixed demo accounts. Data is stored in the per-user application data folder, or in the
 * folder given by {@code -Dhatpass.dataDir=/absolute/path}.
 */
public class Main {
  /** System property that turns on demo mode. */
  public static final String DEMO_PROPERTY = "hatpass.demo";

  /** Entry point. */
  public static void main(String[] args) {
    configureTextRendering();
    DataMode mode = parseMode(args);
    SwingUtilities.invokeLater(() -> start(mode));
  }

  /** Demo mode only when explicitly requested. */
  static DataMode parseMode(String[] args) {
    boolean demoArg = Arrays.asList(args).contains("--demo");
    boolean demoProperty = Boolean.parseBoolean(System.getProperty(DEMO_PROPERTY, "false"));
    return demoArg || demoProperty ? DataMode.DEMO : DataMode.NORMAL;
  }

  private static void start(DataMode mode) {
    try {
      com.formdev.flatlaf.FlatLaf.setPreferredFontFamily(UiTheme.FONT_FAMILY);
      com.formdev.flatlaf.FlatLaf.setPreferredSemiboldFontFamily(UiTheme.FONT_FAMILY);
      UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
    } catch (Exception e) {
      System.err.println("Look and feel could not be loaded: " + e.getClass().getSimpleName());
    }

    Path dataDirectory;
    try {
      dataDirectory = AppPaths.dataDirectory(AppPaths.baseDirectory(), mode);
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      return;
    }
    Path storeFile = AppPaths.storeFile(dataDirectory);
    if (mode == DataMode.NORMAL) {
      offerLegacyImport(storeFile);
    }
    Optional<DataStore> opened = openStore(storeFile, mode);
    if (opened.isEmpty()) {
      return;
    }
    DataStore store = opened.get();
    if (store.migrationBackup() != null) {
      JOptionPane.showMessageDialog(
          null,
          Messages.get("msg_migrated", store.migratedAccounts(), store.migrationBackup()),
          Messages.get("dialog_info_title"),
          JOptionPane.INFORMATION_MESSAGE);
    }

    AuthService authService = new AuthService(store);
    AdminServiceProxy ticketService = TicketService.create(store);
    ReportService reportService =
        new ReportService(ticketService, AppPaths.reportsDirectory(dataDirectory));
    ReceiptService receiptService = new ReceiptService(AppPaths.receiptsDirectory(dataDirectory));
    MainFrame frame = new MainFrame(authService, ticketService, reportService, receiptService);
    frame.setVisible(true);
    if (!frame.ensureAdminAccount()) {
      frame.dispose();
    }
  }

  /** Copies a data file from the old start-folder location, only with the user's consent. */
  private static void offerLegacyImport(Path storeFile) {
    if (Files.exists(storeFile)) {
      return;
    }
    Optional<Path> legacy = LegacyDataImporter.findLegacyStore(Path.of("").toAbsolutePath());
    if (legacy.isEmpty()) {
      return;
    }
    int answer =
        JOptionPane.showConfirmDialog(
            null,
            Messages.get("legacy_import_prompt", legacy.get(), storeFile),
            Messages.get("dialog_confirm_title"),
            JOptionPane.YES_NO_OPTION);
    if (answer != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      LegacyDataImporter.copyToNewLocation(legacy.get(), storeFile);
    } catch (IOException ex) {
      showError(Messages.get("legacy_import_failed") + " " + ex.getClass().getSimpleName());
    }
  }

  /** Opens the store; if the file cannot be read, asks before setting it aside. */
  private static Optional<DataStore> openStore(Path storeFile, DataMode mode) {
    try {
      return Optional.of(new DataStore(storeFile, mode));
    } catch (StoreUnreadableException ex) {
      Object[] options = {Messages.get("unreadable_start_fresh"), Messages.get("unreadable_quit")};
      int choice =
          JOptionPane.showOptionDialog(
              null,
              Messages.get("unreadable_prompt", storeFile),
              Messages.get("dialog_error_title"),
              JOptionPane.YES_NO_OPTION,
              JOptionPane.ERROR_MESSAGE,
              null,
              options,
              options[1]);
      if (choice != 0) {
        return Optional.empty();
      }
      try {
        Path kept = DataStore.setAsideUnreadable(storeFile);
        JOptionPane.showMessageDialog(
            null,
            Messages.get("unreadable_kept", kept),
            Messages.get("dialog_info_title"),
            JOptionPane.INFORMATION_MESSAGE);
        return Optional.of(new DataStore(storeFile, mode));
      } catch (IOException | StoreUnreadableException again) {
        showError(Messages.get("unreadable_failed"));
        return Optional.empty();
      }
    }
  }

  private static void showError(String message) {
    JOptionPane.showMessageDialog(
        null, message, Messages.get("dialog_error_title"), JOptionPane.ERROR_MESSAGE);
  }

  private static void configureTextRendering() {
    System.setProperty("awt.useSystemAAFontSettings", "on");
    System.setProperty("swing.aatext", "true");
  }
}
