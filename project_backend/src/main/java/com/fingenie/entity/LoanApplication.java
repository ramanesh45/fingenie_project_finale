package com.fingenie.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal loanAmount;

    private int tenureMonths;
    private double annualIncome;
    private int creditScore;
    private double existingEmi;
    private String employmentType;
    private String loanPurpose;

    @Enumerated(EnumType.STRING)
    private LoanStatus status = LoanStatus.PENDING;

    private double approvalProbability;
    private double emiAmount;
    private String aiReason;

    @Column(updatable = false)
    private LocalDateTime appliedAt = LocalDateTime.now();

    public enum LoanStatus {
        PENDING, APPROVED, REJECTED
    }
}
