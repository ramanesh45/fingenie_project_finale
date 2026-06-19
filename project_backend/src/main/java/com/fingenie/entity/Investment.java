package com.fingenie.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "investments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String fundName;
    private String fundType;

    @Column(precision = 15, scale = 2)
    private BigDecimal investedAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal currentValue;

    private double returnPercentage;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    @Column(updatable = false)
    private LocalDateTime investedAt = LocalDateTime.now();

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
}
