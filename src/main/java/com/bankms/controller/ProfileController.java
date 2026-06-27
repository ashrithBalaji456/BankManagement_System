package com.bankms.controller;

import com.bankms.dto.ChangePasswordRequest;
import com.bankms.dto.ProfileResponse;
import com.bankms.dto.ProfileUpdateRequest;
import com.bankms.service.AuthService;
import com.bankms.service.AuditService;
import com.bankms.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    private final AuthService authService;
    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<ProfileResponse> get(Authentication authentication) {
        return ResponseEntity.ok(profileService.getProfile(authentication.getName()));
    }

    @PutMapping
    public ResponseEntity<ProfileResponse> update(@Valid @RequestBody ProfileUpdateRequest request, Authentication authentication) {
        return ResponseEntity.ok(profileService.updateProfile(authentication.getName(), request));
    }

    @PostMapping("/password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request, Authentication authentication) {
        authService.changePassword(authentication.getName(), request.getCurrentPassword(), request.getNewPassword());
        auditService.record(authService.findByUsername(authentication.getName()), "PASSWORD_CHANGE_API", "SUCCESS", "Password endpoint completed");
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }
}
