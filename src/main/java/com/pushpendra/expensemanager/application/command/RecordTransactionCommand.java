package com.pushpendra.expensemanager.application.command;
import com.pushpendra.expensemanager.domain.enums.TransactionSource; import com.pushpendra.expensemanager.domain.enums.TransactionType;
import java.math.BigDecimal; import java.time.LocalDate;
public record RecordTransactionCommand(long userId, long categoryId, TransactionType type, BigDecimal amount, String currencyCode, LocalDate transactionDate, String merchantName, String note, TransactionSource source) { }
