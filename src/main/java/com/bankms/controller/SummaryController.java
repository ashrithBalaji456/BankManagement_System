package com.bankms.controller;

import com.bankms.dto.SummaryResponse;
import com.bankms.service.AccountService;
import com.bankms.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SummaryController {
    private final AccountService accountService;
    private final TransactionService transactionService;

    public SummaryController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/summary")
    public ResponseEntity<SummaryResponse> summary(Authentication authentication) {
        var accounts = accountService.getAccountsForUser(authentication.getName());
        var transactions = accountService.getTransactionsForUser(authentication.getName());
        long totalAccounts = accounts.size();
        double totalBalance = accounts.stream().mapToDouble(a -> a.getBalance().doubleValue()).sum();
        long frozenAccounts = accounts.stream().filter(a -> !a.isActive()).count();
        var recentAccounts = accounts.stream().limit(5).map(a -> new SummaryResponse.AccountSummary(
                a.getAccountNumber(), a.getAccountHolder(), a.getAccountType(), a.getBalance().doubleValue(), a.isActive()
        )).toList();
        var recentTransactions = transactions.stream().limit(5).map(tx -> new SummaryResponse.TransactionSummary(
                tx.getId(),
                tx.getAccount() != null ? tx.getAccount().getAccountNumber() : null,
                tx.getType(),
                tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0
        )).toList();
        SummaryResponse response = new SummaryResponse(totalAccounts, totalBalance, transactions.size(), frozenAccounts, recentAccounts, recentTransactions);
        return ResponseEntity.ok(response);
    }
}
