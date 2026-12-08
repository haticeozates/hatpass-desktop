package com.cen302.eticket.ui.admin;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.ReportService;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.ui.AccountPanel;
import com.cen302.eticket.ui.AppShellPanel.Section;
import com.cen302.eticket.ui.AppShellPanel.ShellActions;
import com.cen302.eticket.ui.component.Dialogs;
import com.cen302.eticket.ui.component.UiComponents;
import com.cen302.eticket.ui.table.TableFactory;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

/** Administrator workspace: Overview, Events, Coupons, Sales Reports and Settings. */
public class AdminPanel {
  /** Section ids. */
  public static final String OVERVIEW = "overview";
  public static final String EVENTS = "admin-events";
  public static final String COUPONS = "coupons";
  public static final String SALES = "sales";
  public static final String SETTINGS = "settings";

  private final TicketService ticketService;
  private final ReportService reportService;
  private final Component owner;
  private final ShellActions actions;
  private final AdminOverviewPanel overview;
  private final AdminTicketEditorPanel editor = new AdminTicketEditorPanel();
  private final JTable ticketTable = TableFactory.modernTable();
  private final JPanel eventsSection;
  private final AdminPromoPanel promoPanel = new AdminPromoPanel();
  private final AdminSalesPanel sales;
  private final AccountPanel settings;
  private User currentUser;

  /** Creates the workspace. */
  public AdminPanel(
      TicketService ticketService,
      ReportService reportService,
      Component owner,
      ShellActions actions) {
    this.ticketService = ticketService;
    this.reportService = reportService;
    this.owner = owner;
    this.actions = actions;
    this.overview = new AdminOverviewPanel(ticketService);
    this.sales = new AdminSalesPanel(ticketService, this::exportSalesReport);
    this.settings =
        new AccountPanel(true, ticketService.isDemoMode(), actions, this::resetDemoData);
    this.eventsSection = eventsSection();
    wireActions();
  }

  /** Sections for the app shell. */
  public List<Section> sections() {
    return List.of(
        new Section(OVERVIEW, Messages.get("nav_overview"), Messages.get("overview_sub"), overview),
        new Section(
            EVENTS, Messages.get("nav_events"), Messages.get("admin_events_sub"), eventsSection),
        new Section(COUPONS, Messages.get("nav_coupons"), Messages.get("coupons_sub"), promoPanel),
        new Section(SALES, Messages.get("nav_sales"), Messages.get("sales_sub"), sales),
        new Section(SETTINGS, Messages.get("nav_settings"), Messages.get("settings_sub"), settings));
  }

  /** Reloads all sections. */
  public void refresh(User user) {
    currentUser = user;
    TableFactory.loadAdminTickets(ticketTable, ticketService.searchTickets(""), ticketService::isPast);
    TableFactory.loadPromos(promoPanel.table(), ticketService.getPromoCodes());
    overview.refresh();
    sales.refresh();
    settings.refresh(user);
  }

  public User currentUser() {
    return currentUser;
  }

  public AdminTicketEditorPanel editor() {
    return editor;
  }

  public AdminPromoPanel promoPanel() {
    return promoPanel;
  }

  public JTable ticketTable() {
    return ticketTable;
  }

  private JPanel eventsSection() {
    JPanel section = new JPanel(new BorderLayout(16, 0));
    section.setOpaque(false);
    section.setBorder(new EmptyBorder(12, 24, 22, 24));
    section.add(
        UiComponents.tableCard(
            Messages.get("inventory"), Messages.get("inventory_desc"), ticketTable),
        BorderLayout.CENTER);
    JScrollPane editorScroll = UiComponents.scrollableCard(editor);
    editorScroll.setPreferredSize(new Dimension(360, 0));
    section.add(editorScroll, BorderLayout.EAST);
    return section;
  }

  private void wireActions() {
    editor.onSave(this::saveEvent);
    editor.onNew(this::newEvent);
    editor.onRestock(this::restockSelectedTicket);
    promoPanel.onCreate(this::createPromoCode);
    promoPanel.onActivate(() -> setSelectedPromoCodeActive(true, "msg_promo_activated"));
    promoPanel.onDeactivate(() -> setSelectedPromoCodeActive(false, "msg_promo_deactivated"));
    ticketTable
        .getSelectionModel()
        .addListSelectionListener(
            event -> {
              if (event.getValueIsAdjusting()) {
                return;
              }
              Optional<EventTicket> selected = selectedTicket();
              editor.setEditMode(selected.isPresent(), selected.map(EventTicket::getActivityName)
                  .orElse(null));
              selected.ifPresent(editor::fill);
            });
  }

  private void newEvent() {
    ticketTable.clearSelection();
    editor.clear();
    editor.setEditMode(false, null);
  }

  private void saveEvent() {
    boolean update = editor.isEditing();
    EventTicket ticket = selectedTicket().orElse(null);
    if (update && ticket == null) {
      Dialogs.error(owner, Messages.get("msg_sel_ticket"));
      return;
    }
    try {
      AdminTicketEditorPanel.TicketFormData data = editor.formData();
      if (update) {
        ticketService.updateTicket(
            ticket, data.activity(), data.venue(), data.eventTime(), data.price(), data.stock(),
            data.category(), data.vipPrice(), data.vipStock());
      } else {
        ticketService.createTicket(
            data.activity(), data.venue(), data.eventTime(), data.price(), data.stock(),
            data.category(), data.vipPrice(), data.vipStock());
      }
      newEvent();
      refresh(currentUser);
      Dialogs.info(owner, Messages.get(update ? "msg_ticket_updated" : "msg_ticket_created"));
    } catch (NumberFormatException ex) {
      Dialogs.error(owner, Messages.get(update ? "msg_err_update" : "msg_err_create")
          + Messages.get("err_price_format"));
    } catch (IllegalArgumentException | SecurityException ex) {
      Dialogs.error(owner, Messages.get(update ? "msg_err_update" : "msg_err_create")
          + ex.getMessage());
    }
  }

  private void restockSelectedTicket() {
    EventTicket ticket = selectedTicket().orElse(null);
    if (ticket == null) {
      Dialogs.error(owner, Messages.get("msg_sel_ticket"));
      return;
    }
    try {
      ticketService.restockTicket(ticket, editor.standardRestockAmount(), editor.vipRestockAmount());
      editor.resetRestock();
      refresh(currentUser);
      Dialogs.info(owner, Messages.get("msg_restocked"));
    } catch (IllegalArgumentException | SecurityException ex) {
      Dialogs.error(owner, ex.getMessage());
    }
  }

  private void createPromoCode() {
    try {
      ticketService.createPromoCode(promoPanel.promoCode(), promoPanel.discountPercentage());
      promoPanel.resetForm();
      refresh(currentUser);
      Dialogs.info(owner, Messages.get("msg_promo_created"));
    } catch (IllegalArgumentException | SecurityException ex) {
      Dialogs.error(owner, ex.getMessage());
    }
  }

  private void setSelectedPromoCodeActive(boolean active, String messageKey) {
    String code = promoPanel.selectedPromoCode();
    if (code.isBlank()) {
      Dialogs.error(owner, Messages.get("msg_sel_promo"));
      return;
    }
    try {
      ticketService.setPromoCodeActive(code, active);
      refresh(currentUser);
      Dialogs.info(owner, Messages.get(messageKey));
    } catch (IllegalArgumentException | SecurityException ex) {
      Dialogs.error(owner, ex.getMessage());
    }
  }

  /** Demo mode only: replaces all data with sample data, then signs out. */
  private void resetDemoData() {
    if (!ticketService.isDemoMode()
        || !Dialogs.confirmDestructive(owner, Messages.get("confirm_reset_demo"))) {
      return;
    }
    ticketService.resetDemoData();
    Dialogs.info(owner, Messages.get("msg_demo_reset"));
    actions.logout();
  }

  private void exportSalesReport() {
    try {
      Path report = reportService.exportSalesReport();
      Dialogs.info(owner, Messages.get("msg_csv_exported", report.toAbsolutePath()));
    } catch (IOException ex) {
      Dialogs.error(owner, Messages.get("msg_err_csv") + ex.getMessage());
    } catch (SecurityException ex) {
      Dialogs.error(owner, ex.getMessage());
    }
  }

  private Optional<EventTicket> selectedTicket() {
    int id = TableFactory.selectedId(ticketTable);
    return id == -1 ? Optional.empty() : ticketService.findTicket(id);
  }
}
