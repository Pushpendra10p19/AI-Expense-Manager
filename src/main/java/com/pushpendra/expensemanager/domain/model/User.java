package com.pushpendra.expensemanager.domain.model;

import com.pushpendra.expensemanager.domain.enums.UserStatus;
import com.pushpendra.expensemanager.domain.valueobject.EmailAddress;
import java.time.Instant;
import java.util.Currency;

public record User(Long id, EmailAddress email, String passwordHash, String displayName, Currency defaultCurrency, String timezone, UserStatus status, Instant createdAt, Instant updatedAt) { }
