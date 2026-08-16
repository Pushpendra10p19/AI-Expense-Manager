package com.pushpendra.expensemanager.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.pushpendra.expensemanager.application.dto.CategoryExpenseDto;
import com.pushpendra.expensemanager.application.dto.MonthlyReportDto;
import com.pushpendra.expensemanager.domain.enums.TransactionType;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.repository.CategoryRepository;
import com.pushpendra.expensemanager.domain.repository.FinancialTransactionRepository;

public final class ReportApplicationService {
    private final FinancialTransactionRepository transactions;
    private final CategoryRepository categories;

    public ReportApplicationService(FinancialTransactionRepository transactions, CategoryRepository categories) {
        this.transactions = transactions;
        this.categories = categories;
    }

    public MonthlyReportDto monthly(long userId, YearMonth month) {
        requireUser(userId);
        if (month == null) throw new ValidationException("Report month is required");
        var from = month.atDay(1);
        var to = month.atEndOfMonth();
        var rows = transactions.findByUserAndDateRange(userId, from, to);
        return summarize(month, rows);
    }

    public List<MonthlyReportDto> yearly(long userId, int year) {
        requireUser(userId);
        if (year < 1970 || year > Year.now().getValue() + 1) {
            throw new ValidationException("Invalid report year");
        }
        return java.util.stream.IntStream.rangeClosed(1, 12)
                .mapToObj(m -> monthly(userId, YearMonth.of(year, m)))
                .toList();
    }

    public List<CategoryExpenseDto> categoryExpenses(long userId, YearMonth month) {
        requireUser(userId);
        if (month == null) throw new ValidationException("Report month is required");
        var rows = transactions.findByUserAndDateRange(userId, month.atDay(1), month.atEndOfMonth()).stream()
                .filter(t -> t.type() == TransactionType.EXPENSE)
                .toList();

        Map<Long, BigDecimal> totals = new LinkedHashMap<>();
        rows.forEach(t -> totals.merge(t.categoryId(), t.amount().amount(), BigDecimal::add));

        return totals.entrySet().stream()
                .map(e -> new CategoryExpenseDto(
                        e.getKey(),
                        categories.findAccessibleById(userId, e.getKey())
                                .map(c -> c.name())
                                .orElse("Unknown"),
                        e.getValue()))
                .sorted(Comparator.comparing(CategoryExpenseDto::expense).reversed())
                .toList();
    }

    public MonthlyReportDto incomeVsExpense(long userId, YearMonth month) {
        return monthly(userId, month);
    }

    private MonthlyReportDto summarize(YearMonth month, List<com.pushpendra.expensemanager.domain.model.FinancialTransaction> rows) {
        BigDecimal income = sum(rows, TransactionType.INCOME);
        BigDecimal expense = sum(rows, TransactionType.EXPENSE);
        BigDecimal balance = income.subtract(expense);
        BigDecimal savingsRate = income.signum() == 0
                ? BigDecimal.ZERO
                : balance.multiply(BigDecimal.valueOf(100)).divide(income, 2, RoundingMode.HALF_EVEN);
        return new MonthlyReportDto(month, income, expense, balance, savingsRate);
    }

    private BigDecimal sum(List<com.pushpendra.expensemanager.domain.model.FinancialTransaction> rows, TransactionType type) {
        return rows.stream()
                .filter(t -> t.type() == type)
                .map(t -> t.amount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void requireUser(long userId) {
        if (userId <= 0) throw new ValidationException("Invalid user");
    }
}
