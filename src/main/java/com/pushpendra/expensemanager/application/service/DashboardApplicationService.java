package com.pushpendra.expensemanager.application.service;

import com.pushpendra.expensemanager.application.dto.DashboardDto;
import com.pushpendra.expensemanager.domain.enums.TransactionType;
import com.pushpendra.expensemanager.domain.exception.ValidationException;

public final class DashboardApplicationService {
    private final TransactionApplicationService transactions;
    private final BudgetApplicationService budgets;

    public DashboardApplicationService(TransactionApplicationService transactions, BudgetApplicationService budgets) {
        this.transactions = transactions;
        this.budgets = budgets;
    }

    public DashboardDto currentMonth(long userId) {
        if (userId <= 0) throw new ValidationException("Invalid user");
        var now = java.time.LocalDate.now();
        var from = now.withDayOfMonth(1);
        var to = now.withDayOfMonth(now.lengthOfMonth());
        var income = transactions.total(userId, TransactionType.INCOME, from, to);
        var expense = transactions.total(userId, TransactionType.EXPENSE, from, to);
        var recent = transactions.search(new com.pushpendra.expensemanager.application.query.TransactionSearchQuery(userId, from, to))
                .stream().limit(5).toList();
        return new DashboardDto(income, expense, income.subtract(expense), recent, budgets.list(userId));
    }
}
