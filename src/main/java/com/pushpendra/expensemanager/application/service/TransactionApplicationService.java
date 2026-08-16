package com.pushpendra.expensemanager.application.service;

import com.pushpendra.expensemanager.application.command.RecordTransactionCommand;
import com.pushpendra.expensemanager.application.dto.TransactionDto;
import com.pushpendra.expensemanager.application.query.TransactionSearchQuery;
import com.pushpendra.expensemanager.application.usecase.RecordTransactionUseCase;
import com.pushpendra.expensemanager.application.validator.CommandValidator;
import com.pushpendra.expensemanager.domain.enums.CategoryType;
import com.pushpendra.expensemanager.domain.enums.TransactionStatus;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.model.FinancialTransaction;
import com.pushpendra.expensemanager.domain.repository.CategoryRepository;
import com.pushpendra.expensemanager.domain.repository.FinancialTransactionRepository;
import com.pushpendra.expensemanager.domain.valueobject.Money;
import java.util.Currency; import java.util.List;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;

public final class TransactionApplicationService implements RecordTransactionUseCase {
    private static final Logger LOGGER=LoggerFactory.getLogger(TransactionApplicationService.class);
    private final FinancialTransactionRepository transactions; private final CategoryRepository categories;
    public TransactionApplicationService(FinancialTransactionRepository transactions, CategoryRepository categories) { this.transactions = transactions; this.categories = categories; }
    public TransactionDto record(RecordTransactionCommand command) {
        CommandValidator.require(command != null && command.userId() > 0 && command.categoryId() > 0, "A valid user and category are required");
        CommandValidator.require(command.type() != null && command.transactionDate() != null && command.source() != null, "Transaction type, date, and source are required");
        var category = categories.findAccessibleById(command.userId(), command.categoryId()).orElseThrow(() -> new ValidationException("Category is unavailable to this user"));
        if (!CategoryType.valueOf(command.type().name()).equals(category.type())) throw new ValidationException("Transaction type must match category type");
        var saved = transactions.save(new FinancialTransaction(null, command.userId(), command.categoryId(), command.type(), new Money(command.amount(), Currency.getInstance(command.currencyCode())), command.transactionDate(), command.merchantName(), command.note(), command.source(), TransactionStatus.POSTED, null, null));
        LOGGER.info("Transaction created: transactionId={}, userId={}, type={}",saved.id(),saved.userId(),saved.type());
        return toDto(saved);
    }
    public TransactionDto incomeById(long userId,long id){var value=transactions.findById(userId,id).orElseThrow(()->new ValidationException("Income not found"));if(value.type()!=com.pushpendra.expensemanager.domain.enums.TransactionType.INCOME)throw new ValidationException("Transaction is not income");return toDto(value);}
    public List<TransactionDto> listIncome(long userId){return transactions.findByUserAndDateRange(userId,java.time.LocalDate.of(1970,1,1),java.time.LocalDate.now()).stream().filter(v->v.type()==com.pushpendra.expensemanager.domain.enums.TransactionType.INCOME).map(this::toDto).toList();}
    public TransactionDto updateIncome(long userId,long id,long categoryId,java.math.BigDecimal amount,String currency,java.time.LocalDate date,String source,String description){var current=transactions.findById(userId,id).orElseThrow(()->new ValidationException("Income not found"));if(current.type()!=com.pushpendra.expensemanager.domain.enums.TransactionType.INCOME)throw new ValidationException("Transaction is not income");if(date.isAfter(java.time.LocalDate.now()))throw new ValidationException("Future dates are not allowed");var category=categories.findAccessibleById(userId,categoryId).orElseThrow(()->new ValidationException("Income category is unavailable"));if(category.type()!=CategoryType.INCOME)throw new ValidationException("An income category is required");var saved=transactions.update(new FinancialTransaction(id,userId,categoryId,current.type(),new Money(amount,Currency.getInstance(currency)),date,source,description,current.source(),current.status(),current.createdAt(),current.updatedAt()));LOGGER.info("Income updated: transactionId={}, userId={}",id,userId);return toDto(saved);}
    public void deleteIncome(long userId,long id){var value=transactions.findById(userId,id).orElseThrow(()->new ValidationException("Income not found"));if(value.type()!=com.pushpendra.expensemanager.domain.enums.TransactionType.INCOME)throw new ValidationException("Transaction is not income");transactions.delete(userId,id);LOGGER.info("Income deleted: transactionId={}, userId={}",id,userId);}
    public java.math.BigDecimal total(long userId,com.pushpendra.expensemanager.domain.enums.TransactionType type,java.time.LocalDate from,java.time.LocalDate to){return transactions.findByUserAndDateRange(userId,from,to).stream().filter(v->v.type()==type).map(v->v.amount().amount()).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);}
    public TransactionDto expenseById(long u,long id){var v=transactions.findById(u,id).orElseThrow(()->new ValidationException("Expense not found"));if(v.type()!=com.pushpendra.expensemanager.domain.enums.TransactionType.EXPENSE)throw new ValidationException("Transaction is not expense");return toDto(v);} public List<TransactionDto> listExpenses(long u){return transactions.findByUserAndDateRange(u,java.time.LocalDate.of(1970,1,1),java.time.LocalDate.now()).stream().filter(v->v.type()==com.pushpendra.expensemanager.domain.enums.TransactionType.EXPENSE).map(this::toDto).toList();} public void deleteExpense(long u,long id){expenseById(u,id);transactions.delete(u,id);LOGGER.info("Expense deleted: transactionId={}, userId={}",id,u);}
    public TransactionDto updateExpense(long u,long id,long c,java.math.BigDecimal a,java.time.LocalDate d,String payment,String description){var v=transactions.findById(u,id).orElseThrow(()->new ValidationException("Expense not found"));if(v.type()!=com.pushpendra.expensemanager.domain.enums.TransactionType.EXPENSE)throw new ValidationException("Transaction is not expense");if(d.isAfter(java.time.LocalDate.now()))throw new ValidationException("Future dates are not allowed");var cat=categories.findAccessibleById(u,c).orElseThrow(()->new ValidationException("Expense category is unavailable"));if(cat.type()!=CategoryType.EXPENSE)throw new ValidationException("An expense category is required");var saved=transactions.update(new FinancialTransaction(id,u,c,v.type(),new Money(a,v.amount().currency()),d,payment,description,v.source(),v.status(),v.createdAt(),v.updatedAt()));LOGGER.info("Expense updated: transactionId={}, userId={}",id,u);return toDto(saved);}
    public List<TransactionDto> search(TransactionSearchQuery query) {
        CommandValidator.require(query != null && query.userId() > 0 && query.from() != null && query.to() != null && !query.from().isAfter(query.to()), "A valid date range is required");
        CommandValidator.require(query.minAmount() == null || query.minAmount().signum() >= 0, "Minimum amount cannot be negative");
        CommandValidator.require(query.maxAmount() == null || query.maxAmount().signum() >= 0, "Maximum amount cannot be negative");
        CommandValidator.require(query.minAmount() == null || query.maxAmount() == null || query.minAmount().compareTo(query.maxAmount()) <= 0, "Minimum amount cannot exceed maximum amount");
        var stream = transactions.findByUserAndDateRange(query.userId(), query.from(), query.to()).stream();
        if (query.categoryId() != null) stream = stream.filter(t -> t.categoryId().equals(query.categoryId()));
        if (query.minAmount() != null) stream = stream.filter(t -> t.amount().amount().compareTo(query.minAmount()) >= 0);
        if (query.maxAmount() != null) stream = stream.filter(t -> t.amount().amount().compareTo(query.maxAmount()) <= 0);
        if (query.keyword() != null && !query.keyword().isBlank()) {
            var keyword = query.keyword().trim().toLowerCase();
            stream = stream.filter(t -> (t.merchantName() != null && t.merchantName().toLowerCase().contains(keyword))
                    || (t.note() != null && t.note().toLowerCase().contains(keyword)));
        }
        if (query.type() != null) stream = stream.filter(t -> t.type() == query.type());
        java.util.Comparator<FinancialTransaction> comparator = switch (query.sortField()) {
            case AMOUNT -> java.util.Comparator.comparing(t -> t.amount().amount());
            case CATEGORY -> java.util.Comparator.comparing(t -> t.categoryId());
            case DATE -> java.util.Comparator.comparing(com.pushpendra.expensemanager.domain.model.FinancialTransaction::transactionDate);
        };
        if (!query.ascending()) comparator = comparator.reversed();
        return stream.sorted(comparator.thenComparing(com.pushpendra.expensemanager.domain.model.FinancialTransaction::id)).map(this::toDto).toList();
    }
    private TransactionDto toDto(FinancialTransaction value) { return new TransactionDto(value.id(), value.categoryId(), value.type(), value.amount().amount(), value.amount().currency().getCurrencyCode(), value.transactionDate(), value.merchantName(), value.note()); }
}
