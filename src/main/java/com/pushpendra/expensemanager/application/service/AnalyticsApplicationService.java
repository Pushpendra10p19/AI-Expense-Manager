package com.pushpendra.expensemanager.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;

import com.pushpendra.expensemanager.application.dto.AnalyticsDto;
import com.pushpendra.expensemanager.application.dto.CategoryExpenseDto;
import com.pushpendra.expensemanager.domain.enums.TransactionType;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.repository.CategoryRepository;
import com.pushpendra.expensemanager.domain.repository.FinancialTransactionRepository;

public final class AnalyticsApplicationService {
    private final FinancialTransactionRepository transactions;
    private final CategoryRepository categories;

    public AnalyticsApplicationService(FinancialTransactionRepository transactions, CategoryRepository categories) {
        this.transactions = transactions;
        this.categories = categories;
    }

    public AnalyticsDto expenseAnalytics(long userId, YearMonth fromMonth, YearMonth toMonth) {
        if (userId <= 0 || fromMonth == null || toMonth == null || fromMonth.isAfter(toMonth)) {
            throw new ValidationException("A valid analytics period is required");
        }
        var from = fromMonth.atDay(1);
        var to = toMonth.atEndOfMonth();
        var rows = transactions.findByUserAndDateRange(userId, from, to).stream()
                .filter(t -> t.type() == TransactionType.EXPENSE)
                .toList();
        var total = rows.stream().map(t -> t.amount().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        var days = Math.max(1, java.time.temporal.ChronoUnit.DAYS.between(from, to) + 1);
        var average = total.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_EVEN);

        var categoryTotals = new LinkedHashMap<Long, BigDecimal>();
        rows.forEach(t -> categoryTotals.merge(t.categoryId(), t.amount().amount(), BigDecimal::add));
        var topCategories = categoryTotals.entrySet().stream()
                .map(e -> new CategoryExpenseDto(e.getKey(), categories.findAccessibleById(userId, e.getKey()).map(c -> c.name()).orElse("Unknown"), e.getValue()))
                .sorted(Comparator.comparing(CategoryExpenseDto::expense).reversed())
                .limit(5)
                .toList();

        var monthly = new LinkedHashMap<YearMonth, BigDecimal>();
        for (var month = fromMonth; !month.isAfter(toMonth); month = month.plusMonths(1)) {
            monthly.put(month, BigDecimal.ZERO);
        }
        rows.forEach(t -> monthly.merge(YearMonth.from(t.transactionDate()), t.amount().amount(), BigDecimal::add));
        return new AnalyticsDto(total, average, topCategories, monthly);
    }
}
