package com.pushpendra.expensemanager.application.usecase;
import com.pushpendra.expensemanager.application.command.CreateUserCommand; import com.pushpendra.expensemanager.application.dto.UserDto;
public interface CreateUserUseCase { UserDto create(CreateUserCommand command); }
