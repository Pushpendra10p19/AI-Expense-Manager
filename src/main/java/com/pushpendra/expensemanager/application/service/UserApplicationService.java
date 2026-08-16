package com.pushpendra.expensemanager.application.service;

import com.pushpendra.expensemanager.application.command.CreateUserCommand;
import com.pushpendra.expensemanager.application.dto.UserDto;
import com.pushpendra.expensemanager.application.port.PasswordHasher;
import com.pushpendra.expensemanager.application.usecase.CreateUserUseCase;
import com.pushpendra.expensemanager.application.validator.CommandValidator;
import com.pushpendra.expensemanager.domain.enums.UserStatus;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.model.User;
import com.pushpendra.expensemanager.domain.repository.UserRepository;
import com.pushpendra.expensemanager.domain.valueobject.EmailAddress;
import java.util.Currency;

public final class UserApplicationService implements CreateUserUseCase {
    private final UserRepository users; private final PasswordHasher passwords;
    public UserApplicationService(UserRepository users, PasswordHasher passwords) { this.users = users; this.passwords = passwords; }
    public UserDto create(CreateUserCommand command) {
        CommandValidator.require(command != null, "User command is required");
        CommandValidator.require(command.rawPassword() != null && command.rawPassword().length() >= 12, "Password must contain at least 12 characters");
        CommandValidator.require(command.displayName() != null && !command.displayName().isBlank(), "Display name is required");
        var email = new EmailAddress(command.email());
        if (users.findByEmail(email).isPresent()) throw new ValidationException("Email address is already registered");
        var saved = users.save(new User(null, email, passwords.hash(command.rawPassword()), command.displayName().trim(), Currency.getInstance(command.currencyCode()), command.timezone(), UserStatus.ACTIVE, null, null));
        return new UserDto(saved.id(), saved.email().value(), saved.displayName(), saved.defaultCurrency().getCurrencyCode(), saved.timezone());
    }
    public UserDto login(String email, String password) { var user=users.findByEmail(new EmailAddress(email)).orElseThrow(()->new ValidationException("Invalid email or password")); if(!passwords.matches(password,user.passwordHash()))throw new ValidationException("Invalid email or password"); if(user.status()!=UserStatus.ACTIVE)throw new ValidationException("Account is disabled"); return new UserDto(user.id(),user.email().value(),user.displayName(),user.defaultCurrency().getCurrencyCode(),user.timezone()); }
    public UserDto updateProfile(long id,String displayName,String currency,String timezone) { var u=users.findById(id).orElseThrow(()->new ValidationException("User was not found")); CommandValidator.require(displayName!=null&&!displayName.isBlank()&&timezone!=null&&!timezone.isBlank(),"Display name and timezone are required"); var saved=users.update(new User(u.id(),u.email(),u.passwordHash(),displayName.trim(),Currency.getInstance(currency),timezone.trim(),u.status(),u.createdAt(),u.updatedAt())); return new UserDto(saved.id(),saved.email().value(),saved.displayName(),saved.defaultCurrency().getCurrencyCode(),saved.timezone()); }
    public void changePassword(long id,String currentPassword,String newPassword) { var u=users.findById(id).orElseThrow(()->new ValidationException("User was not found")); if(!passwords.matches(currentPassword,u.passwordHash()))throw new ValidationException("Current password is incorrect"); CommandValidator.require(newPassword!=null&&newPassword.length()>=12,"Password must contain at least 12 characters"); users.update(new User(u.id(),u.email(),passwords.hash(newPassword),u.displayName(),u.defaultCurrency(),u.timezone(),u.status(),u.createdAt(),u.updatedAt())); }
}
