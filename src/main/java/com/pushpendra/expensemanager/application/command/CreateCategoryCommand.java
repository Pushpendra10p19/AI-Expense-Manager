package com.pushpendra.expensemanager.application.command;
import com.pushpendra.expensemanager.domain.enums.CategoryType;
public record CreateCategoryCommand(long userId, String name, CategoryType type, Long parentCategoryId, String icon, String colorHex) { }
