package com.bankms.controller;

import com.bankms.domain.User;
import com.bankms.dto.AuthRequest;
import com.bankms.dto.AuthResponse;
import com.bankms.dto.RegisterRequest;
import com.bankms.dto.RefreshTokenRequest;
import com.bankms.dto.UserResponse;
import com.bankms.service.AuthService;
import com.bankms.service.JwtService;
import com.bankms.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        User user = authService.register(req);
        return ResponseEntity.ok(new UserResponse(user.getId(), user.getUsername(), user.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        User user = authService.findByUsername(req.getUsername());
        String accessToken = jwtService.generateToken(req.getUsername());
        String refreshToken = refreshTokenService.create(user).getToken();
        return ResponseEntity.ok(new AuthResponse(accessToken, refreshToken, user.getUsername()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        var stored = refreshTokenService.validate(request.getRefreshToken());
        User user = stored.getUser();
        String accessToken = jwtService.generateToken(user.getUsername());
        return ResponseEntity.ok(new AuthResponse(accessToken, request.getRefreshToken(), user.getUsername()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody RefreshTokenRequest request) {
        refreshTokenService.delete(request.getRefreshToken());
        return ResponseEntity.ok(java.util.Map.of("message", "Logged out successfully"));
    }
}
