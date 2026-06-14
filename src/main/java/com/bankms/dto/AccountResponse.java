package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class AccountResponse {
    private Long id;
    private String accountNumber;
    private String accountHolder;
    private String accountType;
    private BigDecimal balance;
    private boolean active;
}
