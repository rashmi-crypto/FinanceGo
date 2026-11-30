package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.dto.AccountRequest;
import com.rashmi.FinanceGo.entity.Account;
import com.rashmi.FinanceGo.entity.User;
import com.rashmi.FinanceGo.exception.ResourceConflictException;
import com.rashmi.FinanceGo.exception.ResourceNotFoundException;
import com.rashmi.FinanceGo.repository.AccountRepository;
import com.rashmi.FinanceGo.repository.TransactionRepository;
import com.rashmi.FinanceGo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account create(String ownerEmail, AccountRequest request) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        Account account = new Account();
        account.setOwner(owner);
        account.setName(request.name());
        account.setOpeningBalance(request.openingBalance());
        return accountRepository.save(account);
    }

    public List<Account> listForOwner(String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        return accountRepository.findByOwner(owner);
    }
    public Account update(String ownerEmail, Long accountId, AccountRequest request) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        Account account = accountRepository.findByIdAndOwner(accountId, owner)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        account.setName(request.name());
        account.setOpeningBalance(request.openingBalance());
        return accountRepository.save(account);
    }

    public void delete(String ownerEmail, Long accountId) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        Account account = accountRepository.findByIdAndOwner(accountId, owner)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        if(transactionRepository.existsByAccount(account))
            throw new ResourceConflictException("Account still has transactions");
        accountRepository.delete(account);
    }
}
