package com.cen302.eticket.service;

import com.cen302.eticket.domain.EventTicket;
import com.cen302.eticket.domain.TicketOrder;
import com.cen302.eticket.domain.User;
import com.cen302.eticket.i18n.Messages;
import com.cen302.eticket.persistence.SafeFiles;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/** Sales report as CSV. Values are escaped so spreadsheet programs never run them as formulas. */
public class ReportService {
  private static final DateTimeFormatter FILE_STAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

  private final TicketService ticketService;
  private final Path reportsDirectory;

  /** Report service without an export folder (CSV text only). */
  public ReportService(TicketService ticketService) {
    this(ticketService, null);
  }

  /** Report service that can export to the given folder. */
  public ReportService(TicketService ticketService, Path reportsDirectory) {
    this.ticketService = ticketService;
    this.reportsDirectory = reportsDirectory;
  }

  /** Sales report; amounts are the values stored with each order and are not recalculated. */
  public String salesReportCsv() {
    StringBuilder csv = new StringBuilder(Messages.get("csv_sales_header") + "\n");
    for (TicketOrder order : ticketService.allOrders()) {
      String username =
          ticketService.findUser(order.getUserId())
              .map(User::getUsername)
              .orElse(Messages.get("unknown_user"));
      String activity =
          ticketService.findTicket(order.getTicketId())
              .map(EventTicket::getActivityName)
              .orElse(Messages.get("deleted_ticket"));
      csv.append(order.getId()).append(',')
          .append("ETK-").append(order.getId()).append(',')
          .append(escapeCsv(username)).append(',')
          .append(escapeCsv(activity)).append(',')
          .append(order.getTicketClass()).append(',')
          .append(order.getQuantity()).append(',')
          .append(order.getTotalPrice()).append(',')
          .append(escapeCsv(order.getAppliedPromoCode())).append(',')
          .append(order.getDiscountAmount()).append(',')
          .append(order.getStatus()).append(',')
          .append(order.getPurchaseTime()).append(',')
          .append(amount(order.getTicketSubtotal())).append(',')
          .append(order.hasPriceBreakdown() ? order.getAddOnTotal().toPlainString() : "")
          .append('\n');
    }
    return csv.toString();
  }

  /** Writes the report to a new file in the export folder; existing files are kept. */
  public Path exportSalesReport() throws IOException {
    if (reportsDirectory == null) {
      throw new IllegalStateException("No export folder configured");
    }
    String csv = salesReportCsv();
    Path target =
        SafeFiles.uniqueFile(
            reportsDirectory, "sales-report-" + FILE_STAMP.format(LocalDateTime.now()), ".csv");
    SafeFiles.writeAtomically(target, csv);
    return target;
  }

  public List<TicketOrder> ordersForUser(User user) {
    return ticketService.ordersFor(user);
  }

  public Optional<EventTicket> findTicket(int ticketId) {
    return ticketService.findTicket(ticketId);
  }

  private static String amount(BigDecimal value) {
    return value == null ? "" : value.toPlainString();
  }

  /**
   * Escapes a CSV cell. Text starting with {@code = + - @}, tab or carriage return is
   * prefixed with an apostrophe so spreadsheet programs show it as text, not a formula.
   */
  static String escapeCsv(String value) {
    if (value == null || value.isEmpty()) {
      return "";
    }
    String safe = value;
    char first = safe.charAt(0);
    if (first == '=' || first == '+' || first == '-' || first == '@'
        || first == '\t' || first == '\r') {
      safe = "'" + safe;
    }
    if (safe.contains(",") || safe.contains("\"") || safe.contains("\n") || safe.contains("\r")) {
      return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
    return safe;
  }
}
