package com.pushpendra.expensemanager.domain.valueobject;

import com.pushpendra.expensemanager.domain.exception.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public record Money(BigDecimal amount, Currency currency) {
    public Money {
        if (amount == null || amount.signum() <= 0) throw new ValidationException("Amount must be greater than zero");
        if (currency == null) throw new ValidationException("Currency is required");
        amount = amount.setScale(4, RoundingMode.HALF_EVEN);
    }
}
