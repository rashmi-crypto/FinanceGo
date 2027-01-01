package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.dto.CategoryRequest;
import com.rashmi.FinanceGo.entity.Category;
import com.rashmi.FinanceGo.entity.CategoryType;
import com.rashmi.FinanceGo.entity.Transaction;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.ResourceConflictException;
import com.rashmi.FinanceGo.exception.ResourceNotFoundException;
import com.rashmi.FinanceGo.repository.CategoryRepository;
import com.rashmi.FinanceGo.repository.TransactionRepository;
import com.rashmi.FinanceGo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private static final String UNCATEGORIZED = "Uncategorized";

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           UserRepository userRepository,
                           TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public Category create(String ownerEmail, CategoryRequest request) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        boolean exists = categoryRepository.findByOwner(owner).stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(request.name()));
        if (exists) {
            throw new ResourceConflictException("Category already exists");
        }
        Category category = new Category();
        category.setOwner(owner);
        category.setName(request.name());
        category.setType(request.type());
        return categoryRepository.save(category);
    }

    public List<Category> list(String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        return categoryRepository.findByOwner(owner);
    }

    @Transactional
    public void delete(String ownerEmail, Long categoryId) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        Category category = categoryRepository.findByIdAndOwner(categoryId, owner)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        if (UNCATEGORIZED.equals(category.getName())) {
            throw new ResourceConflictException("The default category cannot be deleted");
        }

        Category fallback = categoryRepository.findByOwner(owner).stream()
                .filter(c -> UNCATEGORIZED.equals(c.getName()))
                .findFirst()
                .orElseGet(() -> {
                    Category c = new Category();
                    c.setOwner(owner);
                    c.setName(UNCATEGORIZED);
                    c.setType(CategoryType.PERSONAL);
                    return categoryRepository.save(c);
                });

        List<Transaction> transactions = transactionRepository.findByOwnerAndCategory(owner, category);
        for (Transaction t : transactions) {
            t.setCategory(fallback);
        }
        transactionRepository.saveAll(transactions);
        categoryRepository.delete(category);
    }
}