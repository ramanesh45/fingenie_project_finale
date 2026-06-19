package com.fingenie.service.interfaces;

import com.fingenie.dto.TransactionRequest;
import com.fingenie.entity.Transaction;

import java.util.List;

public interface TransactionServiceInterface {
    Transaction performTransaction(TransactionRequest request);
    List<Transaction> getTransactionsByUser(Long userId);
    List<Transaction> getFlaggedTransactions();
}
