package com.pushpendra.expensemanager.application.validator;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
public final class CommandValidator { private CommandValidator() {} public static void require(boolean condition, String message) { if (!condition) throw new ValidationException(message); } }
