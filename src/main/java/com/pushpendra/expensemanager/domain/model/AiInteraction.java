package com.pushpendra.expensemanager.domain.model;

import com.pushpendra.expensemanager.domain.enums.AiInteractionStatus;
import com.pushpendra.expensemanager.domain.enums.AiInteractionType;
import java.time.Instant;

public record AiInteraction(Long id, Long userId, AiInteractionType type, String redactedInput, String outputJson, String modelName, AiInteractionStatus status, Instant createdAt) { }
