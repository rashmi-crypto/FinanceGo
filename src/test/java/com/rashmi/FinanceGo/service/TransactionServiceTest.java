package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.dto.TransactionRequest;
import com.rashmi.FinanceGo.entity.Account;
import com.rashmi.FinanceGo.entity.Category;
import com.rashmi.FinanceGo.entity.Transaction;
import com.rashmi.FinanceGo.entity.TransactionType;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.ResourceNotFoundException;
import com.rashmi.FinanceGo.repository.AccountRepository;
import com.rashmi.FinanceGo.repository.CategoryRepository;
import com.rashmi.FinanceGo.repository.TransactionRepository;
import com.rashmi.FinanceGo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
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
class TransactionServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private TransactionRepository transactionRepository;
    @InjectMocks private TransactionService transactionService;

    private User user() {
        User u = new User();
        u.setEmail("a@example.com");
        u.setPasswordHash("stored-hash");
        u.setFullName("User Test");
        return u;
    }

    private TransactionRequest request(TransactionType type) {
        return new TransactionRequest(1L, 2L, type, new BigDecimal("330.00"),
                "Weekend Dinner", LocalDate.of(2026, 10, 29));
    }

    private Transaction transactionOn(LocalDate date) {
        Transaction t = new Transaction();
        t.setDate(date);
        return t;
    }

    @Test
    void create_throws_whenAccountNotOwned() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.create("a@example.com", request(TransactionType.EXPENSE)));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void create_throws_whenCategoryNotOwned() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(new Account()));
        when(categoryRepository.findByIdAndOwner(2L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.create("a@example.com", request(TransactionType.EXPENSE)));

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void create_usesTypeFromRequest() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(new Account()));
        when(categoryRepository.findByIdAndOwner(2L, user)).thenReturn(Optional.of(new Category()));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = transactionService.create("a@example.com", request(TransactionType.INCOME));

        assertEquals(TransactionType.INCOME, result.getType());
        assertEquals(new BigDecimal("330.00"), result.getAmount());
        assertSame(user, result.getOwner());
    }

    @Test
    void update_usesValuesFromRequest() {
        User user = user();
        Transaction existing = new Transaction();
        existing.setType(TransactionType.EXPENSE);
        existing.setAmount(new BigDecimal("100.00"));
        Account account = new Account();
        Category category = new Category();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndOwner(9L, user)).thenReturn(Optional.of(existing));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(account));
        when(categoryRepository.findByIdAndOwner(2L, user)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = transactionService.update("a@example.com", 9L, request(TransactionType.INCOME));

        assertEquals(TransactionType.INCOME, result.getType());
        assertEquals(new BigDecimal("330.00"), result.getAmount());
        assertEquals("Weekend Dinner", result.getNote());
        assertEquals(LocalDate.of(2026, 10, 29), result.getDate());
        assertSame(account, result.getAccount());
        assertSame(category, result.getCategory());
    }

    @Test
    void update_throws_whenAccountNotOwned() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndOwner(9L, user)).thenReturn(Optional.of(new Transaction()));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.update("a@example.com", 9L, request(TransactionType.EXPENSE)));

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void delete_throws_whenNotOwned() {
        User user = user();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndOwner(9L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.delete("a@example.com", 9L));

        verify(transactionRepository, never()).delete(any());
    }

    @Test
    void delete_deletesTransaction() {
        User user = user();
        Transaction existing = new Transaction();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndOwner(9L, user)).thenReturn(Optional.of(existing));

        transactionService.delete("a@example.com", 9L);

        verify(transactionRepository).delete(existing);
    }

    @Test
    void list_filtersByDateRangeInJava_whenBothDatesGiven() {
        User user = user();
        Transaction before = transactionOn(LocalDate.of(2026, 10, 31));
        Transaction first = transactionOn(LocalDate.of(2026, 11, 1));
        Transaction inside = transactionOn(LocalDate.of(2026, 11, 15));
        Transaction last = transactionOn(LocalDate.of(2026, 11, 30));
        Transaction after = transactionOn(LocalDate.of(2026, 12, 1));
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByOwner(user))
                .thenReturn(List.of(before, first, inside, last, after));

        List<Transaction> result = transactionService.list("a@example.com",
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(List.of(first, inside, last), result);
    }

    @Test
    void list_returnsEverything_whenNoDates() {
        User user = user();
        List<Transaction> all = List.of(transactionOn(LocalDate.of(2026, 11, 1)),
                transactionOn(LocalDate.of(2026, 12, 1)));
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(transactionRepository.findByOwner(user)).thenReturn(all);

        assertSame(all, transactionService.list("a@example.com", null, null));
    }
}