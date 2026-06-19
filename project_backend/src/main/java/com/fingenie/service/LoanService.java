package com.fingenie.service;

import com.fingenie.service.interfaces.LoanServiceInterface;
import com.fingenie.dto.LoanRequest;
import com.fingenie.entity.LoanApplication;
import com.fingenie.entity.User;
import com.fingenie.exception.ResourceNotFoundException;
import com.fingenie.repository.LoanApplicationRepository;
import com.fingenie.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI-based Loan Eligibility Prediction.
 * Uses a simple rule-based scoring model (simulating an ML classifier)
 * based on credit score, income, existing EMI burden, and employment type.
 */
@Service
public class LoanService implements LoanServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(LoanService.class);

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public LoanApplication applyForLoan(Long userId, LoanRequest request) {
        logger.info("Processing loan application for user: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LoanApplication loan = new LoanApplication();
        loan.setUser(user);
        loan.setLoanAmount(request.getLoanAmount());
        loan.setTenureMonths(request.getTenureMonths());
        loan.setAnnualIncome(request.getAnnualIncome());
        loan.setCreditScore(request.getCreditScore());
        loan.setExistingEmi(request.getExistingEmi());
        loan.setEmploymentType(request.getEmploymentType());
        loan.setLoanPurpose(request.getLoanPurpose());

        // ---- AI Loan Eligibility Prediction Logic ----
        double probability = predictApprovalProbability(request);
        loan.setApprovalProbability(probability);

        // EMI calculation: standard reducing balance formula
        double emi = calculateEmi(request.getLoanAmount().doubleValue(), request.getTenureMonths());
        loan.setEmiAmount(emi);

        // Decision threshold
        if (probability >= 0.6) {
            loan.setStatus(LoanApplication.LoanStatus.APPROVED);
            loan.setAiReason("Approved: Strong credit score and sufficient income relative to EMI obligations.");
        } else {
            loan.setStatus(LoanApplication.LoanStatus.REJECTED);
            loan.setAiReason(buildRejectionReason(request, probability));
        }

        logger.info("Loan decision: status={}, probability={}", loan.getStatus(), probability);
        return loanApplicationRepository.save(loan);
    }

    private double predictApprovalProbability(LoanRequest req) {
        double score = 0.5; // base score

        // Credit score impact (most influential factor)
        if (req.getCreditScore() >= 750) score += 0.30;
        else if (req.getCreditScore() >= 650) score += 0.15;
        else if (req.getCreditScore() >= 550) score += 0.0;
        else score -= 0.30;

        // Income vs EMI burden (Fixed Obligation to Income Ratio - FOIR)
        double monthlyIncome = req.getAnnualIncome() / 12.0;
        double proposedEmi = calculateEmi(req.getLoanAmount().doubleValue(), req.getTenureMonths());
        double totalEmiObligation = proposedEmi + req.getExistingEmi();
        double foir = monthlyIncome > 0 ? totalEmiObligation / monthlyIncome : 1.0;

        if (foir <= 0.4) score += 0.20;
        else if (foir <= 0.6) score += 0.05;
        else score -= 0.25;

        // Employment type stability
        if ("SALARIED".equalsIgnoreCase(req.getEmploymentType())) score += 0.10;
        else if ("SELF_EMPLOYED".equalsIgnoreCase(req.getEmploymentType())) score += 0.0;
        else score -= 0.05;

        // Clamp between 0 and 1
        return Math.max(0.0, Math.min(1.0, score));
    }

    private String buildRejectionReason(LoanRequest req, double probability) {
        StringBuilder reasons = new StringBuilder("Rejected: ");
        if (req.getCreditScore() < 650) {
            reasons.append("Credit score is below the recommended threshold (650+). ");
        }
        double monthlyIncome = req.getAnnualIncome() / 12.0;
        double emi = calculateEmi(req.getLoanAmount().doubleValue(), req.getTenureMonths());
        double foir = monthlyIncome > 0 ? (emi + req.getExistingEmi()) / monthlyIncome : 1.0;
        if (foir > 0.5) {
            reasons.append("Total EMI obligation exceeds a safe percentage of monthly income. ");
        }
        if (reasons.toString().equals("Rejected: ")) {
            reasons.append("Overall risk profile does not meet approval criteria (score: ")
                   .append(String.format("%.2f", probability)).append(").");
        }
        return reasons.toString();
    }

    /**
     * EMI = [P x R x (1+R)^N] / [(1+R)^N – 1]
     * Using a fixed annual interest rate of 10% (typical personal loan rate).
     */
    private double calculateEmi(double principal, int tenureMonths) {
        double annualRate = 10.0;
        double monthlyRate = annualRate / 12.0 / 100.0;
        if (tenureMonths <= 0) return 0;
        double factor = Math.pow(1 + monthlyRate, tenureMonths);
        return (principal * monthlyRate * factor) / (factor - 1);
    }

    @Override
    public List<LoanApplication> getLoansByUser(Long userId) {
        return loanApplicationRepository.findByUserId(userId);
    }

    @Override
    public List<LoanApplication> getAllLoans() {
        return loanApplicationRepository.findAll();
    }
}
