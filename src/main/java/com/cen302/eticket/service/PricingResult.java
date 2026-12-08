package com.cen302.eticket.service;

import java.math.BigDecimal;

public record PricingResult(
    BigDecimal subTotal, BigDecimal discountAmount, BigDecimal total, String appliedPromoCode) {}
