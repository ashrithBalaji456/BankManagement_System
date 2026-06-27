package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String subject;
    private String message;
    private boolean readFlag;
    private Instant createdAt;
}
