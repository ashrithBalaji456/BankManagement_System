package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OperationResponse {
    private boolean success;
    private String message;
    private Object data;
}
