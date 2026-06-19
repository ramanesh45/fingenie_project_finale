package com.fingenie.service;

import com.fingenie.service.interfaces.TransactionServiceInterface;
import com.fingenie.dto.TransactionRequest;
import com.fingenie.entity.Account;
import com.fingenie.entity.Transaction;
import com.fingenie.exception.InsufficientBalanceException;
import com.fingenie.exception.ResourceNotFoundException;
import com.fingenie.repository.AccountRepository;
import com.fingenie.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService implements TransactionServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Override
    @Transactional
    public Transaction performTransaction(TransactionRequest request) {
        logger.info("Processing transaction: type={}, amount={}", request.getType(), request.getAmount());
        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setToAccountNumber(request.getToAccountNumber());
        transaction.setType(Transaction.TransactionType.valueOf(request.getType()));

        // AI: Categorize transaction
        transaction.setCategory(categorize(request.getDescription()));

        // AI: Fraud detection
        double riskScore = fraudDetectionService.calculateRiskScore(request.getAmount(), account);
        transaction.setRiskScore(riskScore);
        transaction.setFlagged(riskScore > 0.7);

        // Update balance
        if (request.getType().equals("DEPOSIT")) {
            account.setBalance(account.getBalance().add(request.getAmount()));
        } else if (request.getType().equals("WITHDRAWAL") || request.getType().equals("TRANSFER")) {
            if (account.getBalance().compareTo(request.getAmount()) < 0) {
                throw new InsufficientBalanceException("Insufficient balance");
            }
            account.setBalance(account.getBalance().subtract(request.getAmount()));

            // Handle transfer: credit to target account
            if (request.getType().equals("TRANSFER") && request.getToAccountNumber() != null) {
                accountRepository.findByAccountNumber(request.getToAccountNumber())
                        .ifPresent(target -> {
                            target.setBalance(target.getBalance().add(request.getAmount()));
                            accountRepository.save(target);
                        });
            }
        }

        accountRepository.save(account);
        logger.info("Transaction completed. Risk score: {}", riskScore);
        return transactionRepository.save(transaction);
    }

    @Override
    public List<Transaction> getTransactionsByUser(Long userId) {
        return transactionRepository.findByAccount_User_IdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<Transaction> getFlaggedTransactions() {
        return transactionRepository.findByFlaggedTrue();
    }

    private String categorize(String description) {
        if (description == null) return "General";
        String d = description.toLowerCase();
        if (d.contains("food") || d.contains("restaurant") || d.contains("zomato") || d.contains("swiggy")) return "Food";
        if (d.contains("fuel") || d.contains("petrol") || d.contains("travel") || d.contains("uber")) return "Transport";
        if (d.contains("shopping") || d.contains("amazon") || d.contains("flipkart")) return "Shopping";
        if (d.contains("bill") || d.contains("electricity") || d.contains("water") || d.contains("internet")) return "Utilities";
        if (d.contains("salary") || d.contains("income")) return "Income";
        if (d.contains("emi") || d.contains("loan")) return "Loan";
        return "General";
    }
}
