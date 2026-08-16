package com.pushpendra.expensemanager.application.command;
public record CreateUserCommand(String email, String rawPassword, String displayName, String currencyCode, String timezone) { }
