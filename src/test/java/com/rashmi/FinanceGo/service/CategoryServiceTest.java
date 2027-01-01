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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;
    @Mock private TransactionRepository transactionRepository;
    @InjectMocks private CategoryService categoryService;

    private User user() {
        User u = new User();
        u.setEmail("a@example.com");
        u.setPasswordHash("stored-hash");
        u.setFullName("User Test");
        return u;
    }

    @Test
    void create_throws_whenNameExists() {
        User user = user();
        Category existing = new Category();
        existing.setName("Gym");
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByOwner(user)).thenReturn(List.of(existing));

        assertThrows(ResourceConflictException.class, () ->
                categoryService.create("a@example.com", new CategoryRequest("gym", CategoryType.PERSONAL)));

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void create_savesCategory_withNameAndTypeFromRequest() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByOwner(user)).thenReturn(List.of());
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        Category result = categoryService.create("a@example.com",
                new CategoryRequest("Gym", CategoryType.PROFESSIONAL));

        assertEquals("Gym", result.getName());
        assertEquals(CategoryType.PROFESSIONAL, result.getType());
        assertSame(user, result.getOwner());
    }

    @Test
    void list_returnsOwnersCategories() {
        User user = user();
        Category category = new Category();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByOwner(user)).thenReturn(List.of(category));

        List<Category> result = categoryService.list("a@example.com");

        assertEquals(1, result.size());
        assertSame(category, result.get(0));
    }

    @Test
    void delete_throws_whenCategoryNotOwned() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndOwner(5L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.delete("a@example.com", 5L));

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void delete_throws_forUncategorized() {
        User user = user();
        Category category = new Category();
        category.setName("Uncategorized");
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndOwner(5L, user)).thenReturn(Optional.of(category));

        assertThrows(ResourceConflictException.class,
                () -> categoryService.delete("a@example.com", 5L));

        verify(categoryRepository, never()).delete(any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void delete_movesTransactionsToExistingFallback_thenDeletes() {
        User user = user();
        Category category = new Category();
        category.setName("Gym");
        Category fallback = new Category();
        fallback.setName("Uncategorized");
        Transaction t = new Transaction();
        t.setCategory(category);
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndOwner(5L, user)).thenReturn(Optional.of(category));
        when(categoryRepository.findByOwner(user)).thenReturn(List.of(category, fallback));
        when(transactionRepository.findByOwnerAndCategory(user, category)).thenReturn(List.of(t));

        categoryService.delete("a@example.com", 5L);

        assertSame(fallback, t.getCategory());
        verify(transactionRepository).saveAll(List.of(t));
        verify(categoryRepository).delete(category);
    }

    @Test
    void delete_createsFallback_whenMissing() {
        User user = user();
        Category category = new Category();
        category.setName("Gym");
        Transaction t = new Transaction();
        t.setCategory(category);
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndOwner(5L, user)).thenReturn(Optional.of(category));
        when(categoryRepository.findByOwner(user)).thenReturn(List.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.findByOwnerAndCategory(user, category)).thenReturn(List.of(t));

        categoryService.delete("a@example.com", 5L);

        assertEquals("Uncategorized", t.getCategory().getName());
        assertSame(user, t.getCategory().getOwner());
        verify(categoryRepository).delete(category);
    }
}