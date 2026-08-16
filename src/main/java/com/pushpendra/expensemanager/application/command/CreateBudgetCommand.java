package com.pushpendra.expensemanager.application.command;
import java.math.BigDecimal; import java.time.YearMonth;
public record CreateBudgetCommand(long userId, long categoryId, YearMonth month, BigDecimal amountLimit, String currencyCode) { }
