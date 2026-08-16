package com.pushpendra.expensemanager.application.dto;
import java.math.BigDecimal; import java.time.YearMonth;
public record BudgetDto(long id, long categoryId, YearMonth month, BigDecimal limit, String currencyCode) { }
