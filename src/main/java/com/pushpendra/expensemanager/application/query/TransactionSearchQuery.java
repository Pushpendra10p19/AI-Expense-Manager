package com.pushpendra.expensemanager.application.query;

import com.pushpendra.expensemanager.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionSearchQuery(
        long userId,
        LocalDate from,
        LocalDate to,
        Long categoryId,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        String keyword,
        TransactionType type,
        SortField sortField,
        boolean ascending) {

    public enum SortField { DATE, AMOUNT, CATEGORY }

    public TransactionSearchQuery(long userId, LocalDate from, LocalDate to) {
        this(userId, from, to, null, null, null, null, null, SortField.DATE, false);
    }
}
