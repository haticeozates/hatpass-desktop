package com.cen302.eticket.ui.table;

public record TicketRow(
    int id,
    String category,
    String activity,
    String venue,
    String dateTime,
    String price,
    String stock,
    String vipPrice,
    String vipStock,
    StatusCell status) {}
