package com.fingenie.service;

import com.fingenie.dto.LoanRequest;
import com.fingenie.entity.LoanApplication;
import com.fingenie.entity.User;
import com.fingenie.exception.ResourceNotFoundException;
import com.fingenie.repository.LoanApplicationRepository;
import com.fingenie.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService loanService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
    }

    @Test
    void applyForLoan_GoodCredit_Approved() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(loanApplicationRepository.save(any(LoanApplication.class))).thenAnswer(inv -> {
            LoanApplication la = inv.getArgument(0);
            la.setId(1L);
            return la;
        });

        LoanRequest request = new LoanRequest();
        request.setLoanAmount(new BigDecimal("500000"));
        request.setTenureMonths(60);
        request.setAnnualIncome(1200000);
        request.setCreditScore(780);
        request.setExistingEmi(0);
        request.setEmploymentType("SALARIED");
        request.setLoanPurpose("Home renovation");

        LoanApplication result = loanService.applyForLoan(1L, request);

        assertNotNull(result);
        assertEquals(LoanApplication.LoanStatus.APPROVED, result.getStatus());
        assertTrue(result.getApprovalProbability() >= 0.6);
        assertTrue(result.getEmiAmount() > 0);
        assertNotNull(result.getAiReason());
    }

    @Test
    void applyForLoan_BadCredit_Rejected() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(loanApplicationRepository.save(any(LoanApplication.class))).thenAnswer(inv -> {
            LoanApplication la = inv.getArgument(0);
            la.setId(1L);
            return la;
        });

        LoanRequest request = new LoanRequest();
        request.setLoanAmount(new BigDecimal("5000000"));
        request.setTenureMonths(12);
        request.setAnnualIncome(200000);
        request.setCreditScore(450);
        request.setExistingEmi(50000);
        request.setEmploymentType("UNEMPLOYED");
        request.setLoanPurpose("Business");

        LoanApplication result = loanService.applyForLoan(1L, request);

        assertNotNull(result);
        assertEquals(LoanApplication.LoanStatus.REJECTED, result.getStatus());
        assertTrue(result.getApprovalProbability() < 0.6);
    }

    @Test
    void applyForLoan_UserNotFound_ThrowsException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        LoanRequest request = new LoanRequest();
        request.setLoanAmount(new BigDecimal("100000"));
        request.setTenureMonths(24);
        request.setAnnualIncome(600000);
        request.setCreditScore(700);
        request.setExistingEmi(0);
        request.setEmploymentType("SALARIED");

        assertThrows(ResourceNotFoundException.class, () ->
                loanService.applyForLoan(999L, request));
    }
}
