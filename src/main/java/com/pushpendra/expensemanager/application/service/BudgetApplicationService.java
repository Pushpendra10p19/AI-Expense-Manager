package com.pushpendra.expensemanager.application.service;

import com.pushpendra.expensemanager.application.command.CreateBudgetCommand;
import com.pushpendra.expensemanager.application.dto.BudgetDto;
import com.pushpendra.expensemanager.application.dto.BudgetStatusDto;
import com.pushpendra.expensemanager.application.validator.CommandValidator;
import com.pushpendra.expensemanager.domain.enums.TransactionType;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.model.Budget;
import com.pushpendra.expensemanager.domain.repository.BudgetRepository;
import com.pushpendra.expensemanager.domain.repository.CategoryRepository;
import com.pushpendra.expensemanager.domain.repository.FinancialTransactionRepository;
import com.pushpendra.expensemanager.domain.valueobject.Money;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;

public final class BudgetApplicationService {
    private static final Logger LOGGER=LoggerFactory.getLogger(BudgetApplicationService.class);
    private final BudgetRepository budgets;
    private final FinancialTransactionRepository transactions;
    private final CategoryRepository categories;

    public BudgetApplicationService(BudgetRepository budgets, FinancialTransactionRepository transactions, CategoryRepository categories) {
        this.budgets = budgets;
        this.transactions = transactions;
        this.categories = categories;
    }

    public BudgetDto create(CreateBudgetCommand command) {
        CommandValidator.require(command != null && command.userId() > 0 && command.categoryId() > 0 && command.month() != null, "A valid budget owner, category, and month are required");
        if (budgets.findByUserCategoryAndMonth(command.userId(), command.categoryId(), command.month()).isPresent()) throw new ValidationException("A budget already exists for this category and month");
        var saved = budgets.save(new Budget(null, command.userId(), command.categoryId(), command.month(), new Money(command.amountLimit(), Currency.getInstance(command.currencyCode())), null, null));
        return new BudgetDto(saved.id(), saved.categoryId(), saved.month(), saved.limit().amount(), saved.limit().currency().getCurrencyCode());
    }

    public BudgetDto view(long userId,long budgetId){var b=budgets.findById(userId,budgetId).orElseThrow(()->new ValidationException("Budget not found"));return new BudgetDto(b.id(),b.categoryId(),b.month(),b.limit().amount(),b.limit().currency().getCurrencyCode());}

    public BudgetDto update(long userId,long budgetId,java.math.BigDecimal amount){var b=budgets.findById(userId,budgetId).orElseThrow(()->new ValidationException("Budget not found"));var saved=budgets.update(new Budget(b.id(),b.userId(),b.categoryId(),b.month(),new Money(amount,b.limit().currency()),b.createdAt(),b.updatedAt()));LOGGER.info("Budget updated: budgetId={}, userId={}",budgetId,userId);return new BudgetDto(saved.id(),saved.categoryId(),saved.month(),saved.limit().amount(),saved.limit().currency().getCurrencyCode());}

    public void delete(long userId,long budgetId){budgets.delete(userId,budgetId);LOGGER.info("Budget deleted: budgetId={}, userId={}",budgetId,userId);}

    /** All budgets for the user, each enriched with spend-to-date, remaining amount, utilization %, and an exceeded flag. */
    public List<BudgetStatusDto> list(long userId) {
        return budgets.findAllByUser(userId).stream().map(b -> toStatus(userId, b)).toList();
    }

    /** Status for a single budget: spend-to-date, remaining amount, utilization %, and whether it has been exceeded. */
    public BudgetStatusDto status(long userId, long budgetId) {
        var budget = budgets.findById(userId, budgetId).orElseThrow(() -> new ValidationException("Budget not found"));
        return toStatus(userId, budget);
    }

    private BudgetStatusDto toStatus(long userId, Budget budget) {
        var categoryName = categories.findAccessibleById(userId, budget.categoryId())
                .map(com.pushpendra.expensemanager.domain.model.Category::name)
                .orElse("Unknown category");
        var start = budget.month().atDay(1);
        var end = budget.month().atEndOfMonth();
        var spent = transactions.findByUserAndDateRange(userId, start, end).stream()
                .filter(t -> t.type() == TransactionType.EXPENSE && t.categoryId().equals(budget.categoryId()))
                .map(t -> t.amount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var limit = budget.limit().amount();
        var remaining = limit.subtract(spent);
        var utilization = limit.signum() == 0
                ? BigDecimal.ZERO
                : spent.multiply(BigDecimal.valueOf(100)).divide(limit, 2, RoundingMode.HALF_EVEN);
        boolean exceeded = spent.compareTo(limit) > 0;
        return new BudgetStatusDto(budget.id(), budget.categoryId(), categoryName, budget.month(), limit, spent, remaining, utilization, exceeded, budget.limit().currency().getCurrencyCode());
    }
}
