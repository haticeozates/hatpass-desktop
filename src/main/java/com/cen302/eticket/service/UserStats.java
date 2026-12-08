package com.cen302.eticket.service;

import java.math.BigDecimal;

public record UserStats(int activeOrderCount, int activeTicketQuantity, BigDecimal activeTotal) {}
