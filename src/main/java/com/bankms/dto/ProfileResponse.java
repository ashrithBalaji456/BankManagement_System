package com.bankms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ProfileResponse {
    private Long customerId;
    private String fullName;
    private String username;
    private String email;
    private String mobileNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String aadhaarNumber;
    private String panNumber;
    private String address;
    private String city;
    private String state;
    private String pinCode;
    private String country;
    private Instant accountCreationDate;
    private String kycStatus;
    private String accountStatus;
}
