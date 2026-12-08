package com.cen302.eticket.ui;

import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.ui.component.EventArt;
import com.cen302.eticket.ui.component.ModernButton;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

/** Sign-in screen with a code-drawn event illustration and the sign-in form. */
public class LoginPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int FORM_WIDTH = 360;

  private final JTextField usernameField;
  private final JPasswordField passwordField;
  private ModernButton loginButton;

  /** Creates the panel; the actions are run for sign-in, sign-up and language change. */
  public LoginPanel(Runnable loginAction, Runnable registerAction, Runnable languageAction) {
    super(new GridLayout(1, 2));
    setBackground(UiTheme.PAGE);
    usernameField = UiComponents.textField("");
    passwordField = UiComponents.passwordField("");
    styleLoginField(usernameField);
    styleLoginField(passwordField);
    usernameField.addActionListener(event -> passwordField.requestFocusInWindow());
    passwordField.addActionListener(event -> loginAction.run());
    add(artPanel());
    add(formSide(loginAction, registerAction, languageAction));
  }

  /** Login button, used as the window's default button so Enter signs in. */
  public ModernButton loginButton() {
    return loginButton;
  }

  public String username() {
    return usernameField.getText();
  }

  public String password() {
    return new String(passwordField.getPassword());
  }

  /** Fills both fields (used by demo tooling). */
  public void setCredentials(String username, String password) {
    usernameField.setText(username);
    passwordField.setText(password);
  }

  public void clearPassword() {
    passwordField.setText("");
  }

  /** Empties both fields. */
  public void clearCredentials() {
    usernameField.setText("");
    passwordField.setText("");
  }

  private JPanel artPanel() {
    EventArt art = new EventArt();
    art.setLayout(new GridBagLayout());
    JPanel copy = new JPanel(new GridBagLayout());
    copy.setOpaque(false);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    copy.add(UiComponents.label(Messages.get("brand_name"), 14, Font.BOLD, UiTheme.BLUE), gbc);
    gbc.gridy = 1;
    gbc.insets = new Insets(10, 0, 0, 0);
    copy.add(UiComponents.label(Messages.get("app_name"), 38, Font.BOLD, UiTheme.INK), gbc);
    gbc.gridy = 2;
    copy.add(wrapped(Messages.get("app_desc"), 16, UiTheme.INK_SOFT, 340), gbc);

    GridBagConstraints place = new GridBagConstraints();
    place.gridx = 0;
    place.gridy = 0;
    place.weightx = 1.0;
    place.weighty = 1.0;
    place.anchor = GridBagConstraints.NORTHWEST;
    place.insets = new Insets(56, 52, 0, 24);
    art.add(copy, place);
    return art;
  }

  private JPanel formSide(Runnable loginAction, Runnable registerAction, Runnable languageAction) {
    JPanel side = new JPanel(new BorderLayout());
    side.setBackground(UiTheme.PAGE);
    ModernButton language = new ModernButton(languageButtonText(), UiTheme.CARD, UiTheme.INK, true);
    language.addActionListener(event -> languageAction.run());
    JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 28, 20));
    top.setOpaque(false);
    top.add(language);
    side.add(top, BorderLayout.NORTH);
    JPanel center = new JPanel(new GridBagLayout());
    center.setOpaque(false);
    center.add(form(loginAction, registerAction), new GridBagConstraints());
    side.add(center, BorderLayout.CENTER);
    return side;
  }

  private JPanel form(Runnable loginAction, Runnable registerAction) {
    JPanel form = new JPanel(new GridBagLayout());
    form.setOpaque(false);
    form.setBorder(new EmptyBorder(0, 0, 40, 0));
    UiComponents.addFull(
        form, UiComponents.label(Messages.get("welcome"), 30, Font.BOLD, UiTheme.INK), 0, 0);
    UiComponents.addFull(form, wrapped(Messages.get("login_sub"), 14, UiTheme.MUTED, FORM_WIDTH), 0, 1);
    JPanel fields = new JPanel(new GridBagLayout());
    fields.setOpaque(false);
    fields.setPreferredSize(new Dimension(FORM_WIDTH, 150));
    UiComponents.addLabeledField(fields, Messages.get("username"), usernameField, 0);
    UiComponents.addLabeledField(fields, Messages.get("password"), passwordField, 1);
    UiComponents.addFull(form, fields, 0, 2);

    loginButton = new ModernButton(Messages.get("login_btn"), UiTheme.BLUE_DARK, Color.WHITE, false);
    loginButton.addActionListener(event -> loginAction.run());
    ModernButton register =
        new ModernButton(Messages.get("register_btn"), UiTheme.PAGE, UiTheme.INK, true);
    register.addActionListener(event -> registerAction.run());
    JPanel actions = new JPanel(new GridLayout(2, 1, 0, 10));
    actions.setOpaque(false);
    actions.add(loginButton);
    actions.add(register);
    UiComponents.addFull(form, actions, 0, 3);
    return form;
  }

  private static JLabel wrapped(String text, int size, Color color, int width) {
    JLabel label =
        UiComponents.label(
            "<html><div style='width:" + width + "px'>" + text + "</div></html>",
            size,
            Font.PLAIN,
            color);
    label.setBorder(new EmptyBorder(8, 0, 0, 0));
    return label;
  }

  private String languageButtonText() {
    return Messages.isTurkish()
        ? Messages.get("switch_to_english")
        : Messages.get("switch_to_turkish");
  }

  private static void styleLoginField(JTextComponent field) {
    field.setFont(UiTheme.font(15, Font.PLAIN));
    field.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.LINE), new EmptyBorder(11, 14, 11, 14)));
    field.addFocusListener(
        new java.awt.event.FocusAdapter() {
          @Override
          public void focusGained(java.awt.event.FocusEvent event) {
            field.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.BLUE, 2),
                    new EmptyBorder(10, 13, 10, 13)));
          }

          @Override
          public void focusLost(java.awt.event.FocusEvent event) {
            field.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.LINE),
                    new EmptyBorder(11, 14, 11, 14)));
          }
        });
  }
}
