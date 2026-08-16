package com.pushpendra.expensemanager.application.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Consolidated view of a budget against actual spending for its month:
 * how much has been spent, how much remains, utilization percentage,
 * and whether the limit has been exceeded.
 */
public record BudgetStatusDto(
        long id,
        long categoryId,
        String categoryName,
        YearMonth month,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal utilizationPercent,
        boolean exceeded,
        String currencyCode) {

    @Override
    public String toString() {
        return "Budget #" + id + " [" + categoryName + ", " + month + "]: limit=" + limitAmount
                + " " + currencyCode + ", spent=" + spentAmount + ", remaining=" + remainingAmount
                + ", utilization=" + utilizationPercent + "%" + (exceeded ? " -- LIMIT EXCEEDED" : "");
    }
}
