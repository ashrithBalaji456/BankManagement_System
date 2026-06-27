package com.bankms.service;

import com.bankms.domain.Role;
import com.bankms.domain.User;
import com.bankms.dto.RegisterRequest;
import com.bankms.repository.RoleRepository;
import com.bankms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                       NotificationService notificationService, AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    public User register(RegisterRequest req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepository.findByMobileNumber(req.getMobileNumber()).isPresent()) {
            throw new IllegalArgumentException("Mobile number already exists");
        }
        if (userRepository.findByAadhaarNumber(req.getAadhaarNumber()).isPresent()) {
            throw new IllegalArgumentException("Aadhaar number already exists");
        }
        if (userRepository.findByPanNumber(req.getPanNumber()).isPresent()) {
            throw new IllegalArgumentException("PAN number already exists");
        }

        User user = new User();
        user.setFullName(req.getFullName());
        user.setDateOfBirth(req.getDateOfBirth());
        user.setGender(req.getGender());
        user.setMobileNumber(req.getMobileNumber());
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setAadhaarNumber(req.getAadhaarNumber());
        user.setPanNumber(req.getPanNumber());
        user.setAddress(req.getAddress());
        user.setCity(req.getCity());
        user.setState(req.getState());
        user.setPinCode(req.getPinCode());
        user.setCountry(req.getCountry());
        user.setSecurityQuestion(req.getSecurityQuestion());
        user.setSecurityAnswerHash(passwordEncoder.encode(req.getSecurityAnswer().trim().toLowerCase()));
        Role role = roleRepository.findById("CUSTOMER").orElseGet(() -> new Role("CUSTOMER"));
        user.getRoles().add(role);
        roleRepository.save(role);
        User saved = userRepository.save(user);
        notificationService.createNotification(saved, "Welcome Email", "Welcome to Advanced Java Bank. Your customer profile has been created.");
        auditService.record(saved, "REGISTER", "SUCCESS", "Customer onboarding completed");
        return saved;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found for email: " + email));
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = findByUsername(username);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            auditService.record(user, "PASSWORD_CHANGE", "FAILED", "Invalid current password");
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        notificationService.createNotification(user, "Password Changed", "Your password was changed successfully.");
        auditService.record(user, "PASSWORD_CHANGE", "SUCCESS", "Password updated");
    }

    public void resetPassword(String username, String newPassword) {
        User user = findByUsername(username);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        notificationService.createNotification(user, "Password Changed", "Your password was reset successfully.");
        auditService.record(user, "PASSWORD_RESET", "SUCCESS", "Password reset token used");
    }

}
