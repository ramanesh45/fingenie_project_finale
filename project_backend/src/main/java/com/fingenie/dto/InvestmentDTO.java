package com.fingenie.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentDTO {
    private Long id;
    private Long userId;

    @NotBlank(message = "Fund name is required")
    private String fundName;

    @NotBlank(message = "Fund type is required")
    private String fundType;

    @NotNull(message = "Invested amount is required")
    @DecimalMin(value = "0.01", message = "Invested amount must be greater than zero")
    private BigDecimal investedAmount;

    private BigDecimal currentValue;
    private double returnPercentage;

    @NotBlank(message = "Risk level is required")
    private String riskLevel;

    private String investedAt;
}
