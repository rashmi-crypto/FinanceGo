package com.rashmi.FinanceGo.repository;

import com.rashmi.FinanceGo.crypto.CurrentDataKey;
import com.rashmi.FinanceGo.entity.Account;
import com.rashmi.FinanceGo.entity.Category;
import com.rashmi.FinanceGo.entity.CategoryType;
import com.rashmi.FinanceGo.entity.Transaction;
import com.rashmi.FinanceGo.entity.TransactionType;
import com.rashmi.FinanceGo.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransactionRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private EntityManager entityManager;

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

    private Account savedAccount(User owner) {
        Account account = new Account();
        account.setOwner(owner);
        account.setName("Wallet");
        account.setOpeningBalance(new BigDecimal("100.00"));
        return accountRepository.save(account);
    }

    private Category savedCategory(User owner, String name) {
        Category category = new Category();
        category.setOwner(owner);
        category.setName(name);
        category.setType(CategoryType.PERSONAL);
        return categoryRepository.save(category);
    }

    private Transaction savedTransaction(User owner, Account account, Category category) {
        Transaction t = new Transaction();
        t.setOwner(owner);
        t.setAccount(account);
        t.setCategory(category);
        t.setType(TransactionType.EXPENSE);
        t.setAmount(new BigDecimal("350.00"));
        t.setDate(LocalDate.of(2026, 11, 10));
        return transactionRepository.save(t);
    }

    @Test
    void findByIdAndOwner_returnsEmpty_forOtherUser() {
        User owner = savedUser("owner@example.com");
        User other = savedUser("other@example.com");
        Transaction saved = savedTransaction(owner, savedAccount(owner), savedCategory(owner, "Food"));

        Optional<Transaction> result = transactionRepository.findByIdAndOwner(saved.getId(), other);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByOwnerAndCategory_returnsOnlyThatCategorysTransactions() {
        User owner = savedUser("owner@example.com");
        Account account = savedAccount(owner);
        Category food = savedCategory(owner, "Food");
        Category travel = savedCategory(owner, "Travel");
        Transaction inFood = savedTransaction(owner, account, food);
        savedTransaction(owner, account, travel);

        List<Transaction> result = transactionRepository.findByOwnerAndCategory(owner, food);

        assertEquals(1, result.size());
        assertEquals(inFood.getId(), result.get(0).getId());
    }

    @Test
    void existsByAccount_isTrueOnlyForAnAccountWithTransactions() {
        User owner = savedUser("owner@example.com");
        Account used = savedAccount(owner);
        Account unused = savedAccount(owner);
        savedTransaction(owner, used, savedCategory(owner, "Food"));

        assertTrue(transactionRepository.existsByAccount(used));
        assertFalse(transactionRepository.existsByAccount(unused));
    }

    @Test
    void save_thenReload_decryptsAllFields() {
        User owner = savedUser("owner@example.com");
        Transaction t = new Transaction();
        t.setOwner(owner);
        t.setAccount(savedAccount(owner));
        t.setCategory(savedCategory(owner, "Food"));
        t.setType(TransactionType.INCOME);
        t.setAmount(new BigDecimal("250.50"));
        t.setNote("Lunch");
        t.setDate(LocalDate.of(2026, 11, 10));
        Transaction saved = transactionRepository.save(t);

        entityManager.flush();
        entityManager.clear();
        Transaction reloaded = transactionRepository.findById(saved.getId()).orElseThrow();

        assertEquals(TransactionType.INCOME, reloaded.getType());
        assertEquals(new BigDecimal("250.50"), reloaded.getAmount());
        assertEquals("Lunch", reloaded.getNote());
        assertEquals(LocalDate.of(2026, 11, 10), reloaded.getDate());
        assertNotNull(reloaded.getCreatedAt());
    }
}