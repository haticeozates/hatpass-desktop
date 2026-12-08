package com.cen302.eticket.ui.component;

import com.cen302.eticket.i18n.Messages;
import java.awt.Component;
import javax.swing.JOptionPane;

public final class Dialogs {
  private Dialogs() {}

  public static void info(Component owner, String message) {
    JOptionPane.showMessageDialog(owner, message, Messages.get("dialog_info_title"), JOptionPane.INFORMATION_MESSAGE);
  }

  public static void error(Component owner, String message) {
    JOptionPane.showMessageDialog(owner, message, Messages.get("dialog_error_title"), JOptionPane.ERROR_MESSAGE);
  }

  /** Yes/No question for an irreversible action; "No" is the default button. */
  public static boolean confirmDestructive(Component owner, String message) {
    Object[] options = {Messages.get("dialog_yes"), Messages.get("dialog_no")};
    int choice =
        JOptionPane.showOptionDialog(
            owner,
            message,
            Messages.get("dialog_confirm_title"),
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[1]);
    return choice == 0;
  }

  public static boolean confirm(Component owner, String message) {
    return JOptionPane.showConfirmDialog(owner, message, Messages.get("dialog_confirm_title"), JOptionPane.YES_NO_OPTION)
        == JOptionPane.YES_OPTION;
  }
}
