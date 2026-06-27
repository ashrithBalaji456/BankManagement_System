package com.bankms.service;

import com.bankms.domain.User;
import com.bankms.dto.ProfileResponse;
import com.bankms.dto.ProfileUpdateRequest;
import com.bankms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserRepository userRepository;
    private final AuthService authService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public ProfileResponse getProfile(String username) {
        return toProfile(authService.findByUsername(username));
    }

    public ProfileResponse updateProfile(String username, ProfileUpdateRequest request) {
        User user = authService.findByUsername(username);
        userRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> { throw new IllegalArgumentException("Email already exists"); });
        userRepository.findByMobileNumber(request.getMobileNumber())
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> { throw new IllegalArgumentException("Mobile number already exists"); });

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setAddress(request.getAddress());
        user.setCity(request.getCity());
        user.setState(request.getState());
        user.setPinCode(request.getPinCode());
        user.setCountry(request.getCountry());
        User saved = userRepository.save(user);
        notificationService.createNotification(saved, "Profile Updated", "Your profile information was updated successfully.");
        auditService.record(saved, "PROFILE_UPDATE", "SUCCESS", "Customer updated editable profile fields");
        return toProfile(saved);
    }

    private ProfileResponse toProfile(User user) {
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getDateOfBirth(),
                user.getGender(),
                mask(user.getAadhaarNumber(), 4),
                user.getPanNumber(),
                user.getAddress(),
                user.getCity(),
                user.getState(),
                user.getPinCode(),
                user.getCountry(),
                user.getCreatedAt(),
                user.getKycStatus(),
                user.getAccountStatus()
        );
    }

    private String mask(String value, int visible) {
        if (value == null || value.length() <= visible) {
            return value;
        }
        return "X".repeat(value.length() - visible) + value.substring(value.length() - visible);
    }
}
