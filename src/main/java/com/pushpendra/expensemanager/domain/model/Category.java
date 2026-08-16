package com.pushpendra.expensemanager.domain.model;

import com.pushpendra.expensemanager.domain.enums.CategoryType;
import java.time.Instant;

public record Category(Long id, Long userId, Long parentCategoryId, String name, CategoryType type, String icon, String colorHex, boolean systemDefined, boolean archived, Instant createdAt, Instant updatedAt) { }
