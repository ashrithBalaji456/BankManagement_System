package com.bankms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountRequest {
    @NotBlank
    private String accountType;

    @NotBlank
    private String accountHolder;

    @NotBlank
    @Pattern(regexp = "\\d{4}", message = "PIN must be a 4-digit number")
    private String pin;

    @NotNull
    @DecimalMin(value = "500.00", message = "Initial deposit must be at least 500")
    private BigDecimal initialDeposit;
}
