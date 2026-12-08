package com.cen302.eticket.service;

import java.math.BigDecimal;

public record DashboardStats(
    BigDecimal revenue,
    int soldTickets,
    int availableStock,
    int eventCount,
    long criticalStockCount) {}
