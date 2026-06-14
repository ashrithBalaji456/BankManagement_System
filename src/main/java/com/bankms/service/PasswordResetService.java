package com.bankms.service;

import com.bankms.domain.PasswordResetToken;
import com.bankms.domain.User;
import com.bankms.repository.PasswordResetTokenRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class PasswordResetService {
    private final PasswordResetTokenRepository repository;

    public PasswordResetService(PasswordResetTokenRepository repository) {
        this.repository = repository;
    }

    public PasswordResetToken createResetToken(User user) {
        PasswordResetToken token = new PasswordResetToken();
        token.setToken(UUID.randomUUID().toString());
        token.setUser(user);
        token.setExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
        return repository.save(token);
    }

    public User validateResetToken(String token) {
        PasswordResetToken resetToken = repository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid reset token"));
        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            repository.delete(resetToken);
            throw new IllegalArgumentException("Reset token has expired");
        }
        return resetToken.getUser();
    }

    public void deleteToken(String token) {
        repository.findByToken(token).ifPresent(repository::delete);
    }
}
