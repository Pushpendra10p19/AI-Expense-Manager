package com.pushpendra.expensemanager.domain.repository;
import com.pushpendra.expensemanager.domain.model.FinancialTransaction;
import java.time.LocalDate; import java.util.List;
public interface FinancialTransactionRepository { FinancialTransaction save(FinancialTransaction transaction); FinancialTransaction update(FinancialTransaction transaction); void delete(long userId,long transactionId); java.util.Optional<FinancialTransaction> findById(long userId,long transactionId); List<FinancialTransaction> findByUserAndDateRange(long userId, LocalDate from, LocalDate to); }
