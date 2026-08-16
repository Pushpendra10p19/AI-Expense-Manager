package com.pushpendra.expensemanager.application.service;

import com.pushpendra.expensemanager.application.command.CreateCategoryCommand;
import com.pushpendra.expensemanager.application.dto.CategoryDto;
import com.pushpendra.expensemanager.application.validator.CommandValidator;
import com.pushpendra.expensemanager.domain.model.Category;
import com.pushpendra.expensemanager.domain.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CategoryApplicationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryApplicationService.class);
    private final CategoryRepository categories;
    public CategoryApplicationService(CategoryRepository categories) { this.categories = categories; }
    public CategoryDto create(CreateCategoryCommand command) {
        CommandValidator.require(command != null && command.userId() > 0, "A valid user is required");
        CommandValidator.require(command.name() != null && !command.name().isBlank(), "Category name is required");
        CommandValidator.require(command.type() != null, "Category type is required");
        if(categories.findByName(command.userId(),command.name().trim(),command.type()).isPresent()) throw new com.pushpendra.expensemanager.domain.exception.ValidationException("A category with this name already exists");
        var saved = categories.save(new Category(null, command.userId(), command.parentCategoryId(), command.name().trim(), command.type(), command.icon(), command.colorHex(), false, false, null, null));
        LOGGER.info("Category created: categoryId={}, userId={}", saved.id(), command.userId());
        return new CategoryDto(saved.id(), saved.name(), saved.type(), saved.systemDefined());
    }
    public CategoryDto update(long userId,long categoryId,String name,com.pushpendra.expensemanager.domain.enums.CategoryType type){var current=categories.findAccessibleById(userId,categoryId).orElseThrow(()->new com.pushpendra.expensemanager.domain.exception.ValidationException("Category not found"));CommandValidator.require(!current.systemDefined(),"System categories cannot be changed");CommandValidator.require(name!=null&&!name.isBlank()&&type!=null,"Category name and type are required");var existing=categories.findByName(userId,name.trim(),type);if(existing.isPresent()&&existing.get().id()!=categoryId)throw new com.pushpendra.expensemanager.domain.exception.ValidationException("A category with this name already exists");var saved=categories.update(new Category(current.id(),userId,current.parentCategoryId(),name.trim(),type,current.icon(),current.colorHex(),false,false,current.createdAt(),current.updatedAt()));LOGGER.info("Category updated: categoryId={}, userId={}",categoryId,userId);return new CategoryDto(saved.id(),saved.name(),saved.type(),saved.systemDefined());}
    public void delete(long userId,long categoryId){var current=categories.findAccessibleById(userId,categoryId).orElseThrow(()->new com.pushpendra.expensemanager.domain.exception.ValidationException("Category not found"));CommandValidator.require(!current.systemDefined(),"System categories cannot be deleted");categories.archive(userId,categoryId);LOGGER.info("Category archived: categoryId={}, userId={}",categoryId,userId);}
    public java.util.List<CategoryDto> list(long userId){return categories.findActiveForUser(userId).stream().map(c->new CategoryDto(c.id(),c.name(),c.type(),c.systemDefined())).toList();}
}
