package com.bankms.controller;

import com.bankms.dto.SummaryResponse;
import com.bankms.service.AccountService;
import com.bankms.service.TransactionService;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<SummaryResponse> summary() {
        long totalAccounts = accountService.getAllAccounts().size();
        double totalBalance = accountService.getAllAccounts().stream().mapToDouble(a -> a.getBalance().doubleValue()).sum();
        long frozenAccounts = accountService.getAllAccounts().stream().filter(a -> !a.isActive()).count();
        var recentAccounts = accountService.getAllAccounts().stream().limit(5).map(a -> new SummaryResponse.AccountSummary(
                a.getAccountNumber(), a.getAccountHolder(), a.getAccountType(), a.getBalance().doubleValue(), a.isActive()
        )).toList();
        var recentTransactions = transactionService.getRecentTransactionSummaries();
        SummaryResponse response = new SummaryResponse(totalAccounts, totalBalance, transactionService.countAllTransactions(), frozenAccounts, recentAccounts, recentTransactions);
        return ResponseEntity.ok(response);
    }
}
