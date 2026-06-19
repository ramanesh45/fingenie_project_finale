package com.fingenie.service.interfaces;

import com.fingenie.entity.Account;

import java.math.BigDecimal;

public interface FraudDetectionServiceInterface {
    double calculateRiskScore(BigDecimal amount, Account account);
}
