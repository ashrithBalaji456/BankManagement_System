package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SummaryResponse {
    private long totalAccounts;
    private double totalBalance;
    private long transactionCount;
    private long frozenAccounts;
    private List<AccountSummary> recentAccounts;
    private List<TransactionSummary> recentTransactions;

    @Data
    @AllArgsConstructor
    public static class AccountSummary {
        private String accountNumber;
        private String accountHolder;
        private String accountType;
        private double balance;
        private boolean active;
    }

    @Data
    @AllArgsConstructor
    public static class TransactionSummary {
        private Long id;
        private String accountNumber;
        private String type;
        private double amount;
    }
}
