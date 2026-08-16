package com.pushpendra.expensemanager.domain.valueobject;

import com.pushpendra.expensemanager.domain.exception.ValidationException;
import java.util.Locale;
import java.util.regex.Pattern;

public record EmailAddress(String value) {
    private static final Pattern VALID_EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    public EmailAddress {
        if (value == null || !VALID_EMAIL.matcher(value.trim()).matches()) throw new ValidationException("A valid email address is required");
        value = value.trim().toLowerCase(Locale.ROOT);
    }
}
