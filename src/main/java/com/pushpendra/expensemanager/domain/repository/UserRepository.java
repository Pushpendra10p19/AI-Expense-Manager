package com.pushpendra.expensemanager.domain.repository;
import com.pushpendra.expensemanager.domain.model.User;
import com.pushpendra.expensemanager.domain.valueobject.EmailAddress;
import java.util.Optional;
public interface UserRepository { User save(User user); User update(User user); Optional<User> findById(long id); Optional<User> findByEmail(EmailAddress email); }
