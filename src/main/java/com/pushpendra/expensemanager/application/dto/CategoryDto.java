package com.pushpendra.expensemanager.application.dto;
import com.pushpendra.expensemanager.domain.enums.CategoryType;
public record CategoryDto(long id, String name, CategoryType type, boolean systemDefined) { }
