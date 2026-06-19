package com.fingenie.service;

import com.fingenie.entity.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fingenie.repository.TransactionRepository;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private FraudDetectionService fraudDetectionService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setBalance(new BigDecimal("10000.00"));
        when(transactionRepository.findByAccountIdOrderByCreatedAtDesc(1L))
                .thenReturn(Collections.emptyList());
    }

    @Test
    void calculateRiskScore_SmallAmount_LowRisk() {
        double score = fraudDetectionService.calculateRiskScore(
                new BigDecimal("100.00"), testAccount);
        assertTrue(score < 0.3, "Small amount should have low risk score");
    }

    @Test
    void calculateRiskScore_LargePercentage_HighRisk() {
        double score = fraudDetectionService.calculateRiskScore(
                new BigDecimal("9000.00"), testAccount);
        assertTrue(score >= 0.4, "Amount > 80% of balance should have high risk");
    }

    @Test
    void calculateRiskScore_VeryLargeAmount_AddsRisk() {
        double score = fraudDetectionService.calculateRiskScore(
                new BigDecimal("150000.00"), testAccount);
        assertTrue(score >= 0.3, "Amount > 100k should add significant risk");
    }

    @Test
    void calculateRiskScore_CappedAtOne() {
        when(transactionRepository.findByAccountIdOrderByCreatedAtDesc(1L))
                .thenReturn(Collections.emptyList());
        double score = fraudDetectionService.calculateRiskScore(
                new BigDecimal("500000.00"), testAccount);
        assertTrue(score <= 1.0, "Score should never exceed 1.0");
    }
}
