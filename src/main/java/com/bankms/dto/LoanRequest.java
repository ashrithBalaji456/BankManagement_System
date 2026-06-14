package com.bankms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanRequest {
    @NotNull
    private Long userId;

    @NotNull
    @DecimalMin(value = "1000.00", message = "Loan amount must be at least 1000")
    private BigDecimal amount;

    @NotNull
    @Min(value = 6, message = "Tenure must be at least 6 months")
    private Integer tenureMonths;
}
