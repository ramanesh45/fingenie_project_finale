package com.fingenie.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationDTO {
    private Long id;
    private Long userId;
    private String username;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1000", message = "Loan amount must be at least 1000")
    private BigDecimal loanAmount;

    @NotNull(message = "Tenure is required")
    @Min(value = 3, message = "Tenure must be at least 3 months")
    @Max(value = 360, message = "Tenure cannot exceed 360 months")
    private int tenureMonths;

    @NotNull(message = "Annual income is required")
    @DecimalMin(value = "0", message = "Annual income cannot be negative")
    private double annualIncome;

    @NotNull(message = "Credit score is required")
    @Min(value = 300, message = "Credit score must be at least 300")
    @Max(value = 900, message = "Credit score cannot exceed 900")
    private int creditScore;

    @DecimalMin(value = "0", message = "Existing EMI cannot be negative")
    private double existingEmi;

    @NotBlank(message = "Employment type is required")
    private String employmentType;

    private String loanPurpose;
    private String status;
    private double approvalProbability;
    private double emiAmount;
    private String aiReason;
    private String appliedAt;
}
