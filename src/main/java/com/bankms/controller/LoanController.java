package com.bankms.controller;

import com.bankms.domain.LoanApplication;
import com.bankms.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/apply")
    public ResponseEntity<?> apply(@RequestParam Long userId, @RequestParam BigDecimal amount, @RequestParam Integer tenureMonths) {
        LoanApplication la = loanService.apply(userId, amount, tenureMonths);
        return ResponseEntity.ok(la);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LoanApplication>> pending() {
        return ResponseEntity.ok(loanService.listPending());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id, @RequestParam String approver) {
        return ResponseEntity.ok(loanService.approve(id, approver));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id, @RequestParam String approver, @RequestParam(required = false) String remarks) {
        return ResponseEntity.ok(loanService.reject(id, approver, remarks));
    }
}
