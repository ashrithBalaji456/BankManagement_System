package com.bankms.controller;

import com.bankms.domain.Account;
import com.bankms.dto.AccountRequest;
import com.bankms.dto.AccountResponse;
import com.bankms.dto.OperationResponse;
import com.bankms.dto.TransactionResponse;
import com.bankms.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
@Validated
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<OperationResponse> create(@Valid @ModelAttribute AccountRequest request, Authentication authentication) {
        Account account = accountService.createAccount(request, authentication.getName());
        return ResponseEntity.ok(new OperationResponse(true, "Account created successfully", toResponse(account)));
    }

    @GetMapping("/{accNum}")
    public ResponseEntity<AccountResponse> get(@PathVariable String accNum, Authentication authentication) {
        return ResponseEntity.ok(toResponse(accountService.getAccountForUser(accNum, authentication.getName())));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(accountService.getAccountsForUser(authentication.getName()).stream().map(this::toResponse).collect(Collectors.toList()));
    }

    @GetMapping("/{accNum}/transactions")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(@PathVariable String accNum, Authentication authentication) {
        return ResponseEntity.ok(accountService.getTransactionsByAccountNumber(accNum, authentication.getName()).stream()
                .map(this::toTransactionResponse)
                .collect(Collectors.toList()));
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolder(),
                account.getAccountType(),
                account.getBalance(),
                account.isActive()
        );
    }

    private TransactionResponse toTransactionResponse(com.bankms.domain.Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getAccount() != null ? tx.getAccount().getAccountNumber() : null,
                tx.getType(),
                tx.getAmount(),
                tx.getBalanceAfter(),
                tx.getDescription(),
                tx.getCreatedAt()
        );
    }
}
