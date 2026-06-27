package com.bankms.controller;

import com.bankms.dto.AdminSummaryResponse;
import com.bankms.dto.AuditLogResponse;
import com.bankms.dto.ProfileResponse;
import com.bankms.repository.TransactionRepository;
import com.bankms.repository.UserRepository;
import com.bankms.service.AccountService;
import com.bankms.service.AuditService;
import com.bankms.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final AuditService auditService;
    private final ProfileService profileService;

    @GetMapping("/summary")
    public ResponseEntity<AdminSummaryResponse> summary() {
        BigDecimal deposits = transactionRepository.findAll().stream()
                .filter(tx -> "DEPOSIT".equals(tx.getType()) || "OPENING".equals(tx.getType()) || "TRANSFER IN".equals(tx.getType()))
                .map(tx -> tx.getAmount() == null ? BigDecimal.ZERO : tx.getAmount())
                .filter(amount -> amount.signum() > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal withdrawals = transactionRepository.findAll().stream()
                .filter(tx -> "WITHDRAW".equals(tx.getType()) || "TRANSFER OUT".equals(tx.getType()))
                .map(tx -> tx.getAmount() == null ? BigDecimal.ZERO : tx.getAmount().abs())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return ResponseEntity.ok(new AdminSummaryResponse(
                userRepository.count(),
                accountService.countAllAccounts(),
                transactionRepository.count(),
                deposits,
                withdrawals,
                accountService.countActiveAccounts(),
                accountService.countFrozenAccounts()
        ));
    }

    @GetMapping("/customers")
    public ResponseEntity<List<ProfileResponse>> customers() {
        return ResponseEntity.ok(userRepository.findAll().stream()
                .filter(user -> user.getRoles().stream().noneMatch(role -> "ADMIN".equals(role.getName())))
                .map(user -> profileService.getProfile(user.getUsername()))
                .toList());
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogResponse>> auditLogs() {
        return ResponseEntity.ok(auditService.recentLogs());
    }
}
