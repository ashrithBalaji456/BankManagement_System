package com.bankms.controller;

import com.bankms.dto.NotificationResponse;
import com.bankms.service.AuthService;
import com.bankms.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> list(Authentication authentication) {
        var user = authService.findByUsername(authentication.getName());
        return ResponseEntity.ok(notificationService.getNotificationsForUser(user.getId()).stream()
                .map(notification -> new NotificationResponse(
                        notification.getId(),
                        notification.getSubject(),
                        notification.getMessage(),
                        notification.isReadFlag(),
                        notification.getCreatedAt()
                ))
                .toList());
    }
}
