package com.pushpendra.expensemanager.application.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyReportDto(
        YearMonth month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance,
        BigDecimal savingsRatePercent) {
}
