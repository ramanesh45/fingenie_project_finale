package com.fingenie.service;

import com.fingenie.entity.Account;
import com.fingenie.entity.Transaction;
import com.fingenie.exception.InsufficientBalanceException;
import com.fingenie.exception.ResourceNotFoundException;
import com.fingenie.repository.AccountRepository;
import com.fingenie.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private FraudDetectionService fraudDetectionService;

    @InjectMocks
    private TransactionService transactionService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setAccountNumber("ACC123");
        testAccount.setBalance(new BigDecimal("10000.00"));
        testAccount.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void performTransaction_Deposit_Success() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(fraudDetectionService.calculateRiskScore(any(), any())).thenReturn(0.2);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        var request = new com.fingenie.dto.TransactionRequest();
        request.setAccountId(1L);
        request.setAmount(new BigDecimal("5000.00"));
        request.setType("DEPOSIT");
        request.setDescription("Salary credit");

        Transaction result = transactionService.performTransaction(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("5000.00"), result.getAmount());
        assertEquals("Income", result.getCategory());
        assertEquals(new BigDecimal("15000.00"), testAccount.getBalance());
    }

    @Test
    void performTransaction_InsufficientBalance_ThrowsException() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        var request = new com.fingenie.dto.TransactionRequest();
        request.setAccountId(1L);
        request.setAmount(new BigDecimal("50000.00"));
        request.setType("WITHDRAWAL");
        request.setDescription("Large withdrawal");

        assertThrows(InsufficientBalanceException.class, () ->
                transactionService.performTransaction(request));
    }

    @Test
    void performTransaction_AccountNotFound_ThrowsException() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        var request = new com.fingenie.dto.TransactionRequest();
        request.setAccountId(999L);
        request.setAmount(new BigDecimal("1000.00"));
        request.setType("DEPOSIT");

        assertThrows(ResourceNotFoundException.class, () ->
                transactionService.performTransaction(request));
    }
}
