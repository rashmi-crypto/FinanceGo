package com.rashmi.FinanceGo.repository;

import com.rashmi.FinanceGo.crypto.CurrentDataKey;
import com.rashmi.FinanceGo.entity.Category;
import com.rashmi.FinanceGo.entity.CategoryType;
import com.rashmi.FinanceGo.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CategoryRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setKey() {
        CurrentDataKey.set(new byte[32]);
    }

    @AfterEach
    void clearKey() {
        CurrentDataKey.clear();
    }

    private User savedUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash("hash");
        user.setFullName("Test User");
        return userRepository.save(user);
    }

    private Category savedCategory(User owner, String name) {
        Category category = new Category();
        category.setOwner(owner);
        category.setName(name);
        category.setType(CategoryType.PERSONAL);
        return categoryRepository.save(category);
    }

    @Test
    void findByIdAndOwner_returnsEmpty_forOtherUser() {
        User owner = savedUser("owner@example.com");
        User other = savedUser("other@example.com");
        Category saved = savedCategory(owner, "Food");

        Optional<Category> result = categoryRepository.findByIdAndOwner(saved.getId(), other);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByOwner_returnsOnlyThatOwnersCategories() {
        User owner = savedUser("owner@example.com");
        User other = savedUser("other@example.com");
        savedCategory(owner, "Food");
        savedCategory(owner, "Travel");
        savedCategory(other, "Gym");

        List<Category> result = categoryRepository.findByOwner(owner);

        assertEquals(2, result.size());
    }
}