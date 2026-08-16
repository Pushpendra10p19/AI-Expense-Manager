package com.pushpendra.expensemanager.application.dto;

import java.math.BigDecimal;

public record CategoryExpenseDto(long categoryId, String categoryName, BigDecimal expense) {
}
