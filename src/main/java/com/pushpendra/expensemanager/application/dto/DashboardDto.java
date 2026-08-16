package com.pushpendra.expensemanager.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDto(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        List<TransactionDto> recentTransactions,
        List<BudgetStatusDto> budgets) {
}
