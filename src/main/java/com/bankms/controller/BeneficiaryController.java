package com.bankms.controller;

import com.bankms.dto.BeneficiaryRequest;
import com.bankms.dto.BeneficiaryResponse;
import com.bankms.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {
    private final AccountService accountService;

    @GetMapping
    public ResponseEntity<List<BeneficiaryResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(accountService.getBeneficiaries(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<BeneficiaryResponse> add(@Valid @RequestBody BeneficiaryRequest request, Authentication authentication) {
        return ResponseEntity.ok(accountService.addBeneficiary(authentication.getName(), request.getAccountNumber(), request.getNickname()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        accountService.deleteBeneficiary(authentication.getName(), id);
        return ResponseEntity.ok(Map.of("message", "Beneficiary deleted"));
    }
}
