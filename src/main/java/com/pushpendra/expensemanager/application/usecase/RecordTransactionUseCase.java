package com.pushpendra.expensemanager.application.usecase;
import com.pushpendra.expensemanager.application.command.RecordTransactionCommand; import com.pushpendra.expensemanager.application.dto.TransactionDto;
public interface RecordTransactionUseCase { TransactionDto record(RecordTransactionCommand command); }
