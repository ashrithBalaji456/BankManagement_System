package com.bankms.controller;

import com.bankms.dto.PasswordResetRequest;
import com.bankms.dto.ResetPasswordRequest;
import com.bankms.service.AuthService;
import com.bankms.service.PasswordResetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {
    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public PasswordResetController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody PasswordResetRequest request) {
        var user = authService.findByEmail(request.getEmail());
        var token = passwordResetService.createResetToken(user);
        // In production, send email with this token. Here we return it in the response for demo.
        return ResponseEntity.ok(java.util.Map.of("resetToken", token.getToken()));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        var user = passwordResetService.validateResetToken(request.getToken());
        authService.changePassword(user.getUsername(), request.getNewPassword());
        passwordResetService.deleteToken(request.getToken());
        return ResponseEntity.ok(java.util.Map.of("message", "Password reset successfully"));
    }
}
