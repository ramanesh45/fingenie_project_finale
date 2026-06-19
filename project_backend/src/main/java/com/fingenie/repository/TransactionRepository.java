package com.fingenie.repository;

import com.fingenie.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);
    List<Transaction> findByFlaggedTrue();
    List<Transaction> findByAccount_User_IdOrderByCreatedAtDesc(Long userId);
}
