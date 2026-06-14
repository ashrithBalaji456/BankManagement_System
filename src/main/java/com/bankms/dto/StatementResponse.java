package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class StatementResponse {
    private boolean success;
    private String message;
    private AccountResponse account;
    private List<TransactionResponse> transactions;
}
