package com.rashmi.FinanceGo.repository;

import com.rashmi.FinanceGo.crypto.CurrentDataKey;
import com.rashmi.FinanceGo.entity.Account;
import com.rashmi.FinanceGo.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AccountRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AccountRepository accountRepository;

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

    @Test
    void findByIdAndOwner_returnsAccount_forOwner() {
        User owner = savedUser("owner@example.com");
        Account saved = savedAccount(owner);

        Optional<Account> result = accountRepository.findByIdAndOwner(saved.getId(), owner);

        assertTrue(result.isPresent());
        assertEquals("Wallet", result.get().getName());
    }

    @Test
    void findByIdAndOwner_returnsEmpty_forOtherUser() {
        User owner = savedUser("owner@example.com");
        User other = savedUser("other@example.com");
        Account saved = savedAccount(owner);

        Optional<Account> result = accountRepository.findByIdAndOwner(saved.getId(), other);

        assertTrue(result.isEmpty());
    }
}