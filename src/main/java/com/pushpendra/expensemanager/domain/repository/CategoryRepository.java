package com.pushpendra.expensemanager.domain.repository;
import com.pushpendra.expensemanager.domain.model.Category;
import com.pushpendra.expensemanager.domain.enums.CategoryType;
import java.util.List; import java.util.Optional;
public interface CategoryRepository { Category save(Category category); Category update(Category category); void archive(long userId, long categoryId); Optional<Category> findAccessibleById(long userId, long categoryId); Optional<Category> findByName(long userId, String name, CategoryType type); List<Category> findActiveForUser(long userId); }
