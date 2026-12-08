package com.cen302.eticket.ui.user;

import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.service.ReceiptService;
import com.cen302.eticket.service.TicketService;
import com.cen302.eticket.service.command.CancelTicketCommand;
import com.cen302.eticket.service.command.Command;
import com.cen302.eticket.service.command.PurchaseTicketCommand;
import com.cen302.eticket.service.observer.StockObserver;
import com.cen302.eticket.ui.AccountPanel;
import com.cen302.eticket.ui.AppShellPanel.Section;
import com.cen302.eticket.ui.AppShellPanel.ShellActions;
import com.cen302.eticket.ui.component.Dialogs;
import java.awt.Component;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** User workspace: Events, My Tickets and Account sections. */
public class UserPanel implements StockObserver {
  /** Section ids. */
  public static final String EVENTS = "events";
  public static final String MY_TICKETS = "my-tickets";
  public static final String ACCOUNT = "account";

  private final TicketService ticketService;
  private final ReceiptService receiptService;
  private final Component owner;
  private final EventsPanel events;
  private final MyTicketsPanel myTickets;
  private final AccountPanel account;
  private User currentUser;

  /** Creates the workspace and registers for stock changes. */
  public UserPanel(
      TicketService ticketService,
      ReceiptService receiptService,
      Component owner,
      ShellActions actions) {
    this.ticketService = ticketService;
    this.receiptService = receiptService;
    this.owner = owner;
    this.events = new EventsPanel(ticketService, this::buy);
    this.myTickets = new MyTicketsPanel(ticketService, this::cancelSelectedOrder, this::saveReceipt);
    this.account = new AccountPanel(false, ticketService.isDemoMode(), actions, null);
    ticketService.attach(this);
  }

  /** Sections for the app shell. */
  public List<Section> sections() {
    return List.of(
        new Section(EVENTS, Messages.get("nav_events"), Messages.get("events_sub"), events),
        new Section(
            MY_TICKETS, Messages.get("nav_my_tickets"), Messages.get("my_tickets_sub"), myTickets),
        new Section(ACCOUNT, Messages.get("nav_account"), Messages.get("account_sub"), account));
  }

  public EventsPanel events() {
    return events;
  }

  public MyTicketsPanel myTickets() {
    return myTickets;
  }

  /** Stops listening for stock changes. */
  public void detach() {
    ticketService.detach(this);
  }

  @Override
  public void onStockChanged() {
    if (currentUser != null) {
      refresh(currentUser);
    }
  }

  /** Reloads all sections for the signed-in user. */
  public void refresh(User user) {
    currentUser = user;
    events.refresh();
    myTickets.refresh(user);
    account.refresh(user);
  }

  private void buy(PurchasePanel.PurchaseRequest request) {
    try {
      Command<TicketOrder> command =
          new PurchaseTicketCommand(
              ticketService,
              currentUser,
              request.ticket(),
              request.quantity(),
              request.ticketClass(),
              request.promoCode(),
              request.withMeal(),
              request.withFastTrack());
      TicketOrder order = command.execute();
      events.purchasePanel().resetChoices();
      refresh(currentUser);
      Dialogs.info(
          owner,
          Messages.get("msg_purchase_done", order.getId(), order.getTotalPrice().toPlainString()));
    } catch (IllegalArgumentException | SecurityException ex) {
      Dialogs.error(owner, ex.getMessage());
    }
  }

  private void cancelSelectedOrder() {
    TicketOrder order = myTickets.selectedOrder().orElse(null);
    if (order == null) {
      Dialogs.error(owner, Messages.get("msg_sel_order"));
      return;
    }
    try {
      Command<Void> command = new CancelTicketCommand(ticketService, currentUser, order);
      command.execute();
      refresh(currentUser);
      Dialogs.info(owner, Messages.get("msg_order_cancelled"));
    } catch (IllegalArgumentException | SecurityException ex) {
      Dialogs.error(owner, ex.getMessage());
    }
  }

  private void saveReceipt() {
    TicketOrder order = myTickets.selectedOrder().orElse(null);
    if (order == null) {
      Dialogs.error(owner, Messages.get("msg_sel_order"));
      return;
    }
    try {
      Path receipt =
          receiptService.saveReceipt(order, ticketService.findTicket(order.getTicketId()));
      Dialogs.info(owner, Messages.get("msg_receipt_saved") + "\n" + receipt.toAbsolutePath());
    } catch (IOException ex) {
      Dialogs.error(owner, Messages.get("msg_err_receipt") + ex.getMessage());
    }
  }
}
