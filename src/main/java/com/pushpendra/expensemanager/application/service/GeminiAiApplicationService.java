package com.pushpendra.expensemanager.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.pushpendra.expensemanager.application.port.AiTextGenerator;
import com.pushpendra.expensemanager.domain.enums.AiInteractionStatus;
import com.pushpendra.expensemanager.domain.enums.AiInteractionType;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.model.AiInteraction;
import com.pushpendra.expensemanager.domain.repository.AiInteractionRepository;
import com.pushpendra.expensemanager.domain.repository.FinancialTransactionRepository;

public final class GeminiAiApplicationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeminiAiApplicationService.class);
    private final FinancialTransactionRepository transactions;
    private final AiTextGenerator generator;
    private final AiInteractionRepository interactions;
    private final String modelName;

    public GeminiAiApplicationService(FinancialTransactionRepository transactions,
                                      AiTextGenerator generator,
                                      AiInteractionRepository interactions,
                                      String modelName) {
        this.transactions = transactions;
        this.generator = generator;
        this.interactions = interactions;
        this.modelName = modelName;
    }

    public String spendingInsight(long userId, int days) {
        if (userId <= 0 || days < 1 || days > 365) {
            throw new ValidationException("Analysis period must be between 1 and 365 days");
        }

        var to = LocalDate.now();
        var from = to.minusDays(days - 1L);
        var rows = transactions.findByUserAndDateRange(userId, from, to).stream()
                .filter(t -> t.type() == com.pushpendra.expensemanager.domain.enums.TransactionType.EXPENSE)
                .toList();
        var total = rows.stream().map(t -> t.amount().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        var average = rows.isEmpty() ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(days), 2, java.math.RoundingMode.HALF_UP);
        var top = rows.stream()
                .collect(java.util.stream.Collectors.groupingBy(t -> t.categoryId(), java.util.stream.Collectors.reducing(BigDecimal.ZERO, t -> t.amount().amount(), BigDecimal::add)))
                .entrySet().stream().sorted(java.util.Map.Entry.<Long, BigDecimal>comparingByValue().reversed()).limit(5).toList();

        var prompt = buildPrompt(from, to, total, average, top, rows.size());
        var redactedInput = "Spending insight request: user=" + userId + ", period=" + from + ".." + to + ", expenseCount=" + rows.size();
        try {
            var output = generator.generate(prompt);
            interactions.save(new AiInteraction(null, userId, AiInteractionType.INSIGHT, redactedInput, output, modelName, AiInteractionStatus.SUCCESS, Instant.now()));
            LOGGER.info("Gemini spending insight generated: userId={}, days={}", userId, days);
            return output;
        } catch (RuntimeException ex) {
            interactions.save(new AiInteraction(null, userId, AiInteractionType.INSIGHT, redactedInput, "AI request failed", modelName, AiInteractionStatus.FAILED, Instant.now()));
            LOGGER.error("Gemini spending insight failed: userId={}", userId, ex);
            throw ex;
        }
    }

    private String buildPrompt(LocalDate from, LocalDate to, BigDecimal total, BigDecimal average,
                               java.util.List<java.util.Map.Entry<Long, BigDecimal>> top, int count) {
        var topText = top.stream().map(e -> "categoryId=" + e.getKey() + ", amount=" + e.getValue()).toList();
        return """
                You are a personal finance assistant. Analyze the user's expense summary and give practical, concise advice.
                Do not invent transactions or categories. Do not provide investment, tax, or legal advice.
                Return plain text with exactly these sections:
                1. Spending Summary
                2. Biggest Areas
                3. 3 Practical Suggestions
                4. Budget Warning (say None if there is no obvious warning)

                Period: %s to %s
                Expense transaction count: %d
                Total expense: %s
                Average expense per day: %s
                Top category totals: %s
                """.formatted(from, to, count, total, average, topText);
    }
}
