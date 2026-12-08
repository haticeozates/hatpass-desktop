package com.cen302.eticket.ui;

import com.cen302.eticket.domain.Role;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.AdminServiceProxy;
import com.cen302.eticket.service.AuthService;
import com.cen302.eticket.service.AuthSession;
import com.cen302.eticket.service.ReceiptService;
import com.cen302.eticket.service.ReportService;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.AppShellPanel.ShellActions;
import com.cen302.eticket.ui.admin.AdminPanel;
import com.cen302.eticket.ui.component.Dialogs;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.component.UiTheme;
import com.cen302.eticket.ui.user.UserPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.Optional;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

public class MainFrame extends JFrame implements ShellActions {
  private static final long serialVersionUID = 1L;
  private static final String LOGIN = "login";
  private static final String ADMIN = "admin";
  private static final String USER = "user";

  private final AuthService authService;
  private final TicketService ticketService;
  private final ReportService reportService;
  private final ReceiptService receiptService;
  private final CardLayout cards = new CardLayout();
  private final JPanel root = new JPanel(cards);

  private LoginPanel loginPanel;
  private AdminPanel adminPanel;
  private UserPanel userPanel;
  private JLabel adminUserLabel;
  private JLabel userUserLabel;
  private User currentUser;
  private AuthSession session;
  private AppShellPanel adminShell;

  public MainFrame(
      AuthService authService,
      TicketService ticketService,
      ReportService reportService,
      ReceiptService receiptService) {
    super(
        ticketService.isDemoMode()
            ? Messages.get("app_title") + " · " + Messages.get("demo_mode_title")
            : Messages.get("app_title"));
    this.authService = authService;
    this.ticketService = ticketService;
    this.reportService = reportService;
    this.receiptService = receiptService;
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(1180, 680));
    setSize(initialSize());
    setLocationRelativeTo(null);
    root.setBackground(UiTheme.PAGE);
    setContentPane(root);
    buildScreens();
    showLogin();
  }

  private static Dimension initialSize() {
    Dimension wanted = new Dimension(1360, 860);
    if (GraphicsEnvironment.isHeadless()) {
      return wanted;
    }
    Rectangle screen =
        GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    return new Dimension(
        Math.min(wanted.width, screen.width - 40), Math.min(wanted.height, screen.height - 40));
  }

  @Override
  public void dispose() {
    if (userPanel != null) {
      userPanel.detach();
    }
    super.dispose();
  }

  /** User workspace (for tests and demo tooling). */
  public UserPanel userPanel() {
    return userPanel;
  }

  /** Administrator workspace (for tests and demo tooling). */
  public AdminPanel adminPanel() {
    return adminPanel;
  }

  /** Shell of the administrator workspace. */
  public AppShellPanel adminShell() {
    return adminShell;
  }

  private void showLogin() {
    cards.show(root, LOGIN);
    getRootPane().setDefaultButton(loginPanel.loginButton());
  }

  /**
   * In normal mode, asks for the first administrator account when no administrator can
   * sign in. Returns false if the user cancelled.
   */
  public boolean ensureAdminAccount() {
    while (authService.needsAdminSetup()) {
      javax.swing.JTextField name = UiComponents.textField("");
      JPasswordField first = UiComponents.passwordField("");
      JPasswordField second = UiComponents.passwordField("");
      JPanel panel = UiComponents.dialogForm();
      UiComponents.addFull(
          panel,
          UiComponents.label(
              "<html><div style='width:320px'>" + Messages.get("admin_setup_text") + "</div></html>",
              13,
              Font.PLAIN,
              UiTheme.MUTED),
          0,
          0);
      UiComponents.addLabeledField(panel, Messages.get("username"), name, 1);
      UiComponents.addLabeledField(panel, Messages.get("password"), first, 2);
      UiComponents.addLabeledField(panel, Messages.get("password_repeat"), second, 3);
      int result =
          JOptionPane.showConfirmDialog(
              this, panel, Messages.get("admin_setup_title"), JOptionPane.OK_CANCEL_OPTION);
      if (result != JOptionPane.OK_OPTION) {
        return false;
      }
      String password = new String(first.getPassword());
      if (!password.equals(new String(second.getPassword()))) {
        Dialogs.error(this, Messages.get("err_pwd_mismatch"));
        continue;
      }
      try {
        authService.createInitialAdmin(name.getText(), password);
        Dialogs.info(this, Messages.get("msg_admin_created"));
      } catch (IllegalArgumentException | SecurityException ex) {
        Dialogs.error(this, ex.getMessage());
      }
    }
    return true;
  }

  @Override
  public void toggleLanguage() {
    Messages.setTurkish(!Messages.isTurkish());
    java.awt.Point location = getLocation();
    Dimension size = getSize();
    AuthSession savedSession = session;
    dispose();
    MainFrame newFrame = new MainFrame(authService, ticketService, reportService, receiptService);
    newFrame.setSize(size);
    newFrame.setLocation(location);
    newFrame.setVisible(true);
    if (savedSession != null) {
      newFrame.restoreSession(savedSession);
    }
  }

  @Override
  public void changePassword() {
    if (currentUser == null) {
      return;
    }
    JPasswordField current = UiComponents.passwordField("");
    JPasswordField next = UiComponents.passwordField("");
    JPanel panel = UiComponents.dialogForm();
    UiComponents.addLabeledField(panel, Messages.get("curr_pwd"), current, 0);
    UiComponents.addLabeledField(panel, Messages.get("new_pwd"), next, 1);
    int result =
        JOptionPane.showConfirmDialog(this, panel, Messages.get("change_pwd"), JOptionPane.OK_CANCEL_OPTION);
    if (result != JOptionPane.OK_OPTION) {
      return;
    }
    try {
      authService.changePassword(currentUser, new String(current.getPassword()), new String(next.getPassword()));
      Dialogs.info(this, Messages.get("msg_pwd_changed"));
    } catch (IllegalArgumentException ex) {
      Dialogs.error(this, ex.getMessage());
    }
  }

  @Override
  public void deleteAccount() {
    if (currentUser == null) {
      return;
    }
    int result =
        JOptionPane.showConfirmDialog(
            this, Messages.get("del_acc_prompt"), Messages.get("delete_acc"), JOptionPane.YES_NO_OPTION);
    if (result != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      authService.deleteAccount(currentUser);
      Dialogs.info(this, Messages.get("msg_acc_deleted"));
      logout();
    } catch (IllegalArgumentException ex) {
      Dialogs.error(this, ex.getMessage());
    }
  }

  @Override
  public void logout() {
    currentUser = null;
    session = null;
    if (ticketService instanceof AdminServiceProxy proxy) {
      proxy.startSession(null);
    }
    loginPanel.clearCredentials();
    showLogin();
  }

  private void buildScreens() {
    root.removeAll();
    loginPanel = new LoginPanel(this::login, this::register, this::toggleLanguage);
    adminPanel = new AdminPanel(ticketService, reportService, this, this);
    userPanel = new UserPanel(ticketService, receiptService, this, this);
    adminUserLabel = UiComponents.label("", 13, Font.PLAIN, UiTheme.MUTED);
    userUserLabel = UiComponents.label("", 13, Font.PLAIN, UiTheme.MUTED);
    root.add(loginPanel, LOGIN);
    adminShell =
        new AppShellPanel(
            Messages.get("admin_workspace"), adminUserLabel, adminPanel.sections(), this);
    root.add(adminShell, ADMIN);
    root.add(
        new AppShellPanel(
            Messages.get("user_workspace"), userUserLabel, userPanel.sections(), this),
        USER);
  }

  private void login() {
    Optional<AuthSession> signedIn =
        authService.signIn(loginPanel.username(), loginPanel.password());
    if (signedIn.isEmpty()) {
      Dialogs.error(this, Messages.get("msg_invalid_login"));
      return;
    }
    loginPanel.clearPassword();
    restoreSession(signedIn.get());
  }

  private void register() {
    try {
      User user = authService.register(loginPanel.username(), loginPanel.password());
      Dialogs.info(this, Messages.get("msg_acc_created", user.getUsername()));
    } catch (IllegalArgumentException ex) {
      Dialogs.error(this, ex.getMessage());
    }
  }

  private void restoreSession(AuthSession signedIn) {
    session = signedIn;
    currentUser = signedIn.user();
    if (ticketService instanceof AdminServiceProxy proxy) {
      proxy.startSession(signedIn);
    }
    getRootPane().setDefaultButton(null);
    if (currentUser.getRole() == Role.ADMIN) {
      adminUserLabel.setText(Messages.get("signed_in", currentUser.getUsername()));
      adminPanel.refresh(currentUser);
      cards.show(root, ADMIN);
    } else {
      userUserLabel.setText(Messages.get("signed_in", currentUser.getUsername()));
      userPanel.refresh(currentUser);
      cards.show(root, USER);
    }
  }
}
