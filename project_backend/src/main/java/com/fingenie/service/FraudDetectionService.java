package com.fingenie.service;

import com.fingenie.service.interfaces.FraudDetectionServiceInterface;
import com.fingenie.entity.Account;
import com.fingenie.entity.Transaction;
import com.fingenie.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Simple AI-based Fraud Detection Engine.
 * Uses rule-based scoring (simulating an ML risk model) based on:
 *  - Transaction amount vs average balance
 *  - Frequency of transactions in a short time window
 *  - Large sudden withdrawals
 */
@Service
public class FraudDetectionService implements FraudDetectionServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(FraudDetectionService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    public double calculateRiskScore(BigDecimal amount, Account account) {
        logger.debug("Calculating risk score for amount: {}", amount);
        double score = 0.0;

        BigDecimal balance = account.getBalance();

        // Rule 1: Amount is a large percentage of balance
        if (balance.compareTo(BigDecimal.ZERO) > 0) {
            double ratio = amount.doubleValue() / balance.doubleValue();
            if (ratio > 0.8) score += 0.4;
            else if (ratio > 0.5) score += 0.2;
        }

        // Rule 2: Very large absolute amount
        if (amount.doubleValue() > 100000) score += 0.3;
        else if (amount.doubleValue() > 50000) score += 0.15;

        // Rule 3: Too many transactions in last 10 minutes
        List<Transaction> recent = transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());
        long recentCount = recent.stream()
                .filter(t -> t.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(10)))
                .count();
        if (recentCount >= 5) score += 0.3;
        else if (recentCount >= 3) score += 0.15;

        // Cap score at 1.0
        double finalScore = Math.min(score, 1.0);
        logger.debug("Risk score calculated: {}", finalScore);
        return finalScore;
    }
}
