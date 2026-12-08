package com.cen302.eticket.ui.table;

public record OrderRow(
    int id,
    String code,
    String user,
    String activity,
    String ticketClass,
    int quantity,
    String total,
    String promo,
    String discount,
    StatusCell status,
    String purchaseDate) {}
