package com.pushpendra.expensemanager.application.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public record AnalyticsDto(
        BigDecimal totalExpense,
        BigDecimal averageDailyExpense,
        List<CategoryExpenseDto> topCategories,
        Map<YearMonth, BigDecimal> monthlySpendingTrend) {
}
