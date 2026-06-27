package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class AdminSummaryResponse {
    private long totalCustomers;
    private long totalAccounts;
    private long totalTransactions;
    private BigDecimal totalDeposits;
    private BigDecimal totalWithdrawals;
    private long activeAccounts;
    private long frozenAccounts;
}
