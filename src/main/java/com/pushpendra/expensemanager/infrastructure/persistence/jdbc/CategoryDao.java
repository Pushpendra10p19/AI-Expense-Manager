package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;
import com.pushpendra.expensemanager.domain.model.Category; import java.util.List; import java.util.Optional;
public interface CategoryDao { Category insert(Category category); Category update(Category category); void archive(long userId,long categoryId); Optional<Category> findAccessibleById(long userId, long categoryId); Optional<Category> findByName(long userId,String name,String type); List<Category> findActiveForUser(long userId); }
