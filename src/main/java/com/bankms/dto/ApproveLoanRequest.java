package com.bankms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApproveLoanRequest {
    @NotBlank
    private String approver;
    private String remarks;
}
