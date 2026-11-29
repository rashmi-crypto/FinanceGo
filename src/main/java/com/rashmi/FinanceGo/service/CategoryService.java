package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.dto.CategoryRequest;
import com.rashmi.FinanceGo.entity.Category;
import com.rashmi.FinanceGo.entity.CategoryType;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.ResourceConflictException;
import com.rashmi.FinanceGo.repository.CategoryRepository;
import com.rashmi.FinanceGo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public Category create(String ownerEmail, CategoryRequest request) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        if(categoryRepository.existsByOwnerAndName(owner,request.name()))
            throw new ResourceConflictException("Category already exixts");
        Category category = new Category();
        category.setOwner(owner);
        category.setName("Travel");
        category.setType(CategoryType.PERSONAL);
        return categoryRepository.save(category);
    }

    public List<Category> list(String ownerEmail) {
        User owner= userRepository.findByEmail(ownerEmail).orElseThrow();
        return categoryRepository.findByOwner(owner);
    }
}
