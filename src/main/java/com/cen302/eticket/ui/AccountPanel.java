package com.cen302.eticket.ui;

import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.ui.AppShellPanel.ShellActions;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.RoundedPanel;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Account page shared by users and administrators. Administrators in demo mode also get
 * the sample-data reset here, away from the everyday screens.
 */
public class AccountPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final JLabel username = UiComponents.label("-", 15, Font.BOLD, UiTheme.INK);
  private final JLabel role = UiComponents.label("-", 15, Font.BOLD, UiTheme.INK);
  private final JLabel mode = UiComponents.label("-", 15, Font.BOLD, UiTheme.INK);
  private final boolean demo;

  /**
   * Creates the page.
   *
   * @param resetDemoData action for the demo reset, or null for regular users
   */
  public AccountPanel(boolean admin, boolean demo, ShellActions actions, Runnable resetDemoData) {
    super(new BorderLayout());
    this.demo = demo;
    setOpaque(false);
    setBorder(new EmptyBorder(12, 24, 24, 24));
    JPanel column = new JPanel(new GridBagLayout());
    column.setOpaque(false);
    int row = 0;
    addCard(column, profileCard(), row++);
    addCard(column, preferencesCard(actions), row++);
    if (admin) {
      addCard(column, demoCard(resetDemoData), row++);
    } else {
      addCard(column, deleteCard(actions), row++);
    }
    GridBagConstraints filler = new GridBagConstraints();
    filler.gridy = row;
    filler.weighty = 1.0;
    JPanel spacer = new JPanel();
    spacer.setOpaque(false);
    column.add(spacer, filler);
    add(UiComponents.scrollableCard(column), BorderLayout.CENTER);
  }

  /** Shows the signed-in account. */
  public void refresh(User user) {
    username.setText(user.getUsername());
    role.setText(Messages.get(user.getRole() == Role.ADMIN ? "role_admin" : "role_user"));
    mode.setText(Messages.get(demo ? "mode_demo" : "mode_normal"));
  }

  private RoundedPanel profileCard() {
    JPanel facts = new JPanel(new GridBagLayout());
    facts.setOpaque(false);
    addFact(facts, Messages.get("username"), username, 0);
    addFact(facts, Messages.get("account_role"), role, 1);
    addFact(facts, Messages.get("account_mode"), mode, 2);
    return card(Messages.get("account_profile"), null, facts);
  }

  private RoundedPanel preferencesCard(ShellActions actions) {
    ModernButton language = UiComponents.ghostButton(AppShellPanel.languageButtonText());
    ModernButton password = UiComponents.ghostButton(Messages.get("change_pwd"));
    language.addActionListener(event -> actions.toggleLanguage());
    password.addActionListener(event -> actions.changePassword());
    return card(Messages.get("account_preferences"), null, buttonRow(language, password));
  }

  private RoundedPanel deleteCard(ShellActions actions) {
    ModernButton delete = UiComponents.button(Messages.get("delete_acc"), UiTheme.RED);
    delete.addActionListener(event -> actions.deleteAccount());
    return card(Messages.get("delete_acc"), Messages.get("delete_acc_desc"), buttonRow(delete));
  }

  private RoundedPanel demoCard(Runnable resetDemoData) {
    if (!demo || resetDemoData == null) {
      return card(
          Messages.get("demo_settings_title"),
          Messages.get("demo_settings_unavailable"),
          new JPanel());
    }
    ModernButton reset = UiComponents.button(Messages.get("reset_demo_btn"), UiTheme.RED);
    reset.setName("reset-demo");
    reset.addActionListener(event -> resetDemoData.run());
    return card(
        Messages.get("demo_settings_title"), Messages.get("demo_settings_desc"), buttonRow(reset));
  }

  private static JPanel buttonRow(ModernButton... buttons) {
    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    row.setOpaque(false);
    for (int i = 0; i < buttons.length; i++) {
      if (i > 0) {
        row.add(javax.swing.Box.createHorizontalStrut(10));
      }
      row.add(buttons[i]);
    }
    return row;
  }

  private static void addFact(JPanel panel, String name, JLabel value, int row) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(row == 0 ? 0 : 10, 0, 0, 24);
    panel.add(UiComponents.label(name, 13, Font.PLAIN, UiTheme.MUTED), gbc);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    gbc.insets = new Insets(row == 0 ? 0 : 10, 0, 0, 0);
    panel.add(value, gbc);
  }

  private static RoundedPanel card(String heading, String description, JPanel body) {
    RoundedPanel card = new RoundedPanel(18, UiTheme.CARD);
    card.setLayout(new GridBagLayout());
    card.setBorder(new EmptyBorder(18, 20, 18, 20));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;
    card.add(UiComponents.label(heading, 17, Font.BOLD, UiTheme.INK), gbc);
    if (description != null) {
      gbc.gridy = 1;
      gbc.insets = new Insets(6, 0, 0, 0);
      card.add(
          UiComponents.label(
              "<html><div style='width:520px'>" + description + "</div></html>",
              13,
              Font.PLAIN,
              UiTheme.MUTED),
          gbc);
    }
    body.setOpaque(false);
    gbc.gridy = 2;
    gbc.insets = new Insets(14, 0, 0, 0);
    card.add(body, gbc);
    return card;
  }

  private static void addCard(JPanel column, JPanel card, int row) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = row;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.NORTH;
    gbc.insets = new Insets(row == 0 ? 0 : 14, 0, 0, 0);
    column.add(card, gbc);
  }
}
