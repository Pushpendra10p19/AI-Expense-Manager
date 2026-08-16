package com.pushpendra.expensemanager.domain.model;

import com.pushpendra.expensemanager.domain.enums.ReportType;
import java.time.Instant;
import java.time.LocalDate;

public record ReportSnapshot(Long id, Long userId, ReportType type, LocalDate periodStart, LocalDate periodEnd, String payloadJson, Instant generatedAt) { }
