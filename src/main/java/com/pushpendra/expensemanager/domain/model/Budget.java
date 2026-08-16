package com.pushpendra.expensemanager.domain.model;

import com.pushpendra.expensemanager.domain.valueobject.Money;
import java.time.Instant;
import java.time.YearMonth;

public record Budget(Long id, Long userId, Long categoryId, YearMonth month, Money limit, Instant createdAt, Instant updatedAt) { }
