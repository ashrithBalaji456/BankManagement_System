package com.bankms.controller;

import com.bankms.domain.Account;
import com.bankms.dto.OperationResponse;
import com.bankms.dto.StatementResponse;
import com.bankms.dto.TransactionResponse;
import com.bankms.service.AccountService;
import com.bankms.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class OperationController {
    private final AccountService accountService;
    private final TransactionService transactionService;

    public OperationController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<OperationResponse> deposit(
            @RequestParam @NotBlank String accountNumber,
            @RequestParam @DecimalMin(value = "1.00", message = "Deposit amount must be positive") BigDecimal amount,
            Authentication authentication
    ) {
        Account account = accountService.deposit(accountNumber, amount, authentication.getName());
        return ResponseEntity.ok(new OperationResponse(true, "Deposit completed", toResponse(account)));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<OperationResponse> withdraw(
            @RequestParam @NotBlank String accountNumber,
            @RequestParam @DecimalMin(value = "1.00", message = "Withdrawal amount must be positive") BigDecimal amount,
            @RequestParam @Pattern(regexp = "\\d{4}", message = "PIN must be a 4-digit number") String pin,
            Authentication authentication
    ) {
        Account account = accountService.withdraw(accountNumber, amount, pin, authentication.getName());
        return ResponseEntity.ok(new OperationResponse(true, "Withdrawal completed", toResponse(account)));
    }

    @PostMapping("/transfer")
    public ResponseEntity<OperationResponse> transfer(
            @RequestParam @NotBlank String fromAccount,
            @RequestParam @NotBlank String toAccount,
            @RequestParam @DecimalMin(value = "1.00", message = "Transfer amount must be positive") BigDecimal amount,
            @RequestParam @Pattern(regexp = "\\d{4}", message = "PIN must be a 4-digit number") String pin,
            Authentication authentication
    ) {
        var request = new com.bankms.dto.TransferRequest();
        request.setFromAccount(fromAccount);
        request.setToAccount(toAccount);
        request.setAmount(amount);
        request.setPin(pin);
        Account account = accountService.transfer(request, authentication.getName());
        return ResponseEntity.ok(new OperationResponse(true, "Transfer completed", toResponse(account)));
    }

    @PostMapping("/freeze")
    public ResponseEntity<OperationResponse> freeze(
            @RequestParam @NotBlank String accountNumber,
            Authentication authentication
    ) {
        Account account = accountService.changeStatus(accountNumber, false, authentication.getName());
        return ResponseEntity.ok(new OperationResponse(true, "Account frozen", toResponse(account)));
    }

    @PostMapping("/unfreeze")
    public ResponseEntity<OperationResponse> unfreeze(
            @RequestParam @NotBlank String accountNumber,
            Authentication authentication
    ) {
        Account account = accountService.changeStatus(accountNumber, true, authentication.getName());
        return ResponseEntity.ok(new OperationResponse(true, "Account reactivated", toResponse(account)));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> transactions(Authentication authentication) {
        return ResponseEntity.ok(accountService.getTransactionsForUser(authentication.getName()).stream()
                .map(this::toTransactionResponse)
                .collect(Collectors.toList()));
    }

    @PostMapping("/statement")
    public ResponseEntity<StatementResponse> statement(
            @RequestParam @NotBlank String accountNumber,
            @RequestParam @Pattern(regexp = "\\d{4}", message = "PIN must be a 4-digit number") String pin,
            Authentication authentication
    ) {
        Account account = accountService.getAccountStatement(accountNumber, pin, authentication.getName());
        var transactions = accountService.getTransactionsByAccountNumber(accountNumber, authentication.getName()).stream()
                .map(this::toTransactionResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new StatementResponse(true, "Statement loaded", toResponse(account), transactions));
    }

    private com.bankms.dto.AccountResponse toResponse(Account account) {
        return new com.bankms.dto.AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolder(),
                account.getAccountType(),
                account.getBalance(),
                account.isActive()
        );
    }

    private TransactionResponse toTransactionResponse(com.bankms.domain.Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount() != null ? transaction.getAccount().getAccountNumber() : null,
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
