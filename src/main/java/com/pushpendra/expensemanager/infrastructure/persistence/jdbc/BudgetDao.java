package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;
import com.pushpendra.expensemanager.domain.model.Budget; import java.time.YearMonth; import java.util.List; import java.util.Optional;
public interface BudgetDao { Budget insert(Budget budget); Budget update(Budget budget); void delete(long userId,long budgetId); Optional<Budget> findById(long userId,long budgetId); Optional<Budget> findByUserCategoryAndMonth(long userId, long categoryId, YearMonth month); List<Budget> findAllByUser(long userId); }
