package com.pushpendra.expensemanager.domain.model;

import com.pushpendra.expensemanager.domain.enums.TransactionSource;
import com.pushpendra.expensemanager.domain.enums.TransactionStatus;
import com.pushpendra.expensemanager.domain.enums.TransactionType;
import com.pushpendra.expensemanager.domain.valueobject.Money;
import java.time.Instant;
import java.time.LocalDate;

public record FinancialTransaction(Long id, Long userId, Long categoryId, TransactionType type, Money amount, LocalDate transactionDate, String merchantName, String note, TransactionSource source, TransactionStatus status, Instant createdAt, Instant updatedAt) { }
