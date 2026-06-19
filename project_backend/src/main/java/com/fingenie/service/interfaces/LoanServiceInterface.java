package com.fingenie.service.interfaces;

import com.fingenie.dto.LoanRequest;
import com.fingenie.entity.LoanApplication;

import java.util.List;

public interface LoanServiceInterface {
    LoanApplication applyForLoan(Long userId, LoanRequest request);
    List<LoanApplication> getLoansByUser(Long userId);
    List<LoanApplication> getAllLoans();
}
