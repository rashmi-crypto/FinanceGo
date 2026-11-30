package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.dto.AccountRequest;
import com.rashmi.FinanceGo.entity.Account;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.ResourceConflictException;
import com.rashmi.FinanceGo.exception.ResourceNotFoundException;
import com.rashmi.FinanceGo.repository.AccountRepository;
import com.rashmi.FinanceGo.repository.TransactionRepository;
import com.rashmi.FinanceGo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @InjectMocks
    private AccountService accountService;
    @Test
        void create_savesAccountForOwner(){
            User user = new User();
            user.setEmail("a@example.com");
            user.setPasswordHash("stored-hash");
            when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
            when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        AccountRequest request = new AccountRequest("Wallet", new BigDecimal("100.00"));
        Account result = accountService.create("a@example.com", request);
            assertEquals("Wallet",result.getName());
            assertEquals(new BigDecimal("100.00"), result.getOpeningBalance());
            assertSame(user,result.getOwner());
        }
        @Test
        void create_throws_whenOwnerMissing()
        {
            AccountRequest request = new AccountRequest("Wallet", new BigDecimal("100.00"));
            assertThrows(NoSuchElementException.class,() -> accountService.create("a@example.com",request));
            verifyNoInteractions(accountRepository);
        }
        @Test
    void listForOwner_returnsOnlyThatOwnersAccounts()
        {
            User user = new User();
            user.setEmail("a@example.com");
            user.setPasswordHash("passhash");
            when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
            Account account = new Account();
            account.setName("Wallet");
            when(accountRepository.findByOwner(user)).thenReturn(List.of(account));
            List<Account> result = accountService.listForOwner("a@example.com");
            assertEquals(1,result.size());
            assertSame(account,result.get(0));
        }
        @Test
    void update_changesNameAndBalance()
        {
            User user= new User();
            user.setEmail("a@example.com");
            Account account=new Account();
            account.setName("Old");
            account.setOpeningBalance(new BigDecimal("1000.00"));
            when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
            when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(account));
            when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
            Account result = accountService.update("a@example.com", 1L,
                    new AccountRequest("New", new BigDecimal("75.00")));
            assertEquals("New", result.getName());
            assertEquals(new BigDecimal("75.00"), result.getOpeningBalance());
        }
    @Test
    void delete_throws_whenAccountHasTransactions() {
        User user = new User();
        user.setEmail("a@example.com");
        Account account = new Account();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(account));
        when(transactionRepository.existsByAccount(account)).thenReturn(true);
        assertThrows(ResourceConflictException.class,
                () -> accountService.delete("a@example.com", 1L));
        verify(accountRepository, never()).delete(any());
    }
    @Test
    void update_throws_whenAccountNotOwned()
    {
        User user=new User();
        user.setEmail("a@example.com");
        Account account = new Account();
        AccountRequest request = new AccountRequest("Wallet", new BigDecimal("100.00"));
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1l,user)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                ()-> accountService.update("a@example.com",1L,request));
        verify(accountRepository, never()).save(any());
    }
    @Test
    void delete_deletesAccount_whenNoTransactions()
    {
        User user = new User();
        user.setEmail("a@example.com");
        Account account = new Account();
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.of(account));
        when(transactionRepository.existsByAccount(account)).thenReturn(false);
        accountService.delete("a@example.com", 1L);
        verify(accountRepository).delete(account);
    }
    @Test
    void delete_throws_whenAccountNotOwned() {
        User user = new User();
        user.setEmail("a@example.com");
        when(userRepository.findByEmail("a@example.com")).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndOwner(1L, user)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> accountService.delete("a@example.com", 1L));
        verify(accountRepository, never()).delete(any());
        verifyNoInteractions(transactionRepository);
    }
}
