package com.cen302.eticket.service;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.OrderStatus;
import com.cen302.eticket.domain.TicketClass;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.SafeFiles;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class ReceiptService {
  private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final Path receiptDirectory;

  /** Receipts are written to the given folder (inside the application data folder). */
  public ReceiptService(Path receiptDirectory) {
    this.receiptDirectory = receiptDirectory;
  }

  public Path saveReceipt(TicketOrder order, Optional<EventTicket> ticket) throws IOException {
    Path receiptFile =
        SafeFiles.uniqueFile(receiptDirectory, "ETICKET-RECEIPT-ETK-" + order.getId(), ".txt");
    SafeFiles.writeAtomically(receiptFile, receiptText(order, ticket));
    return receiptFile;
  }

  public String receiptText(TicketOrder order, Optional<EventTicket> ticket) {
    String activityName = ticket.map(EventTicket::getActivityName).orElse(Messages.get("deleted_ticket"));
    String venue = ticket.map(EventTicket::getVenue).orElse("-");
    String eventTime = ticket.map(EventTicket::getEventTime).map(DATE_TIME::format).orElse("-");
    String ticketClass =
        order.getTicketClass() == TicketClass.VIP ? Messages.get("vip") : Messages.get("standard");
    String promo = order.getAppliedPromoCode().isEmpty() ? "-" : order.getAppliedPromoCode();
    BigDecimal discountAmount = order.getDiscountAmount();
    String discount = discountAmount.compareTo(BigDecimal.ZERO) > 0 ? discountAmount + " TL" : "-";

    StringBuilder receipt = new StringBuilder();
    receipt.append("==================================================\n");
    receipt.append(String.format("* %-46s *\n", center(Messages.get("receipt_title"), 46)));
    receipt.append("==================================================\n");
    receipt.append(line(label("receipt_ticket_code"), "ETK-" + order.getId()));
    receipt.append(line(label("receipt_purchase_date"), DATE_TIME.format(order.getPurchaseTime())));
    receipt.append(line(label("receipt_status"), statusText(order)));
    receipt.append("--------------------------------------------------\n");
    receipt.append(line(label("receipt_activity"), activityName));
    receipt.append(line(label("receipt_venue"), venue));
    receipt.append(line(label("receipt_event_date"), eventTime));
    receipt.append("--------------------------------------------------\n");
    receipt.append(line(label("receipt_class"), ticketClass));
    receipt.append(line(label("receipt_quantity"), String.valueOf(order.getQuantity())));
    if (order.hasPriceBreakdown()) {
      receipt.append(line(label("receipt_unit_price"), order.getUnitPrice() + " TL"));
      receipt.append(line(label("receipt_ticket_subtotal"), order.getTicketSubtotal() + " TL"));
    }
    receipt.append(line(label("receipt_promo_code"), promo));
    receipt.append(line(label("receipt_discount"), discount));
    if (order.hasPriceBreakdown()) {
      if (order.getMealTotal().signum() > 0) {
        receipt.append(line(label("receipt_meal"), order.getMealTotal() + " TL"));
      }
      if (order.getFastTrackTotal().signum() > 0) {
        receipt.append(line(label("receipt_fast_track"), order.getFastTrackTotal() + " TL"));
      }
    }
    receipt.append(line(label("receipt_total_paid"), order.getTotalPrice() + " TL"));
    receipt.append("==================================================\n");
    receipt.append(String.format("* %-46s *\n", center(Messages.get("receipt_footer"), 46)));
    receipt.append("==================================================\n");
    return receipt.toString();
  }

  private String statusText(TicketOrder order) {
    return order.getStatus() == OrderStatus.CANCELLED
        ? Messages.get("status_cancelled")
        : Messages.get("status_active");
  }

  private String label(String key) {
    return Messages.get(key);
  }

  private String line(String label, String value) {
    return String.format("  %-16s : %s\n", label, value);
  }

  private String center(String text, int len) {
    if (text.length() >= len) {
      return text.substring(0, len);
    }
    int padding = len - text.length();
    int left = padding / 2;
    int right = padding - left;
    return " ".repeat(left) + text + " ".repeat(right);
  }
}
