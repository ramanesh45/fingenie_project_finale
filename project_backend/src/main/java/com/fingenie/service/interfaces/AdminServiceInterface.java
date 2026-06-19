package com.fingenie.service.interfaces;

import com.fingenie.dto.UserDTO;
import com.fingenie.entity.LoanApplication;
import com.fingenie.entity.Transaction;

import java.util.List;
import java.util.Map;

public interface AdminServiceInterface {
    Map<String, Object> getDashboard();
    List<UserDTO> getAllUsers();
    List<LoanApplication> getAllLoans();
    List<Transaction> getFlaggedTransactions();
}
