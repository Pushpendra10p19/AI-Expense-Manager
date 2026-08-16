package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;
import com.pushpendra.expensemanager.domain.model.User; import java.util.Optional;
public interface UserDao { User insert(User user); User update(User user); Optional<User> findById(long id); Optional<User> findByEmail(String email); }
