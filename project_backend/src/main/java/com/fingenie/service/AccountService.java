package com.fingenie.service;

import com.fingenie.entity.Account;
import com.fingenie.entity.User;
import com.fingenie.exception.BadRequestException;
import com.fingenie.exception.ResourceNotFoundException;
import com.fingenie.repository.AccountRepository;
import com.fingenie.repository.UserRepository;
import com.fingenie.service.interfaces.AccountServiceInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccountService implements AccountServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Account> getAccountsByUser(Long userId) {
        return accountRepository.findByUserId(userId);
    }

    @Override
    public Account getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }

    @Override
    public Account createAccount(Long userId, String accountType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Account.AccountType type;
        try {
            type = Account.AccountType.valueOf(accountType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid account type: " + accountType);
        }

        Account account = new Account();
        account.setUser(user);
        account.setAccountNumber("ACC" + System.currentTimeMillis());
        account.setAccountType(type);
        account.setBalance(BigDecimal.ZERO);

        Account saved = accountRepository.save(account);
        logger.info("Created new {} account for user: {}", accountType, user.getUsername());
        return saved;
    }

    @Override
    public Map<String, Object> getAdminDashboardData() {
        logger.info("Fetching admin dashboard data");
        Map<String, Object> data = new HashMap<>();
        data.put("totalAccounts", accountRepository.count());
        BigDecimal totalBalance = accountRepository.findAll().stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalBalance", totalBalance);
        return data;
    }
}
