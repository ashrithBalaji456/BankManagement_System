package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BeneficiaryResponse {
    private Long id;
    private String accountNumber;
    private String accountHolder;
    private String accountType;
    private String nickname;
}
