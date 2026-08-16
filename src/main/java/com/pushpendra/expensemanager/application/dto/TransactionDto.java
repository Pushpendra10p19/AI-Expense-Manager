package com.pushpendra.expensemanager.application.dto;
import com.pushpendra.expensemanager.domain.enums.TransactionType; import java.math.BigDecimal; import java.time.LocalDate;
public record TransactionDto(long id, long categoryId, TransactionType type, BigDecimal amount, String currencyCode, LocalDate date, String merchantName, String note) { }
