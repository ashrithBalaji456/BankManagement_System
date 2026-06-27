package com.bankms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterRequest {
    @NotBlank
    private String fullName;

    @Past
    private LocalDate dateOfBirth;

    @NotBlank
    private String gender;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be a valid Indian number")
    private String mobileNumber;

    @NotBlank
    private String username;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$",
            message = "Password must be 8+ chars with uppercase, lowercase, number, and symbol")
    private String password;

    @NotBlank
    private String confirmPassword;

    @Pattern(regexp = "^\\d{12}$", message = "Aadhaar must be 12 digits")
    private String aadhaarNumber;

    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$", message = "PAN must be like ABCDE1234F")
    private String panNumber;

    @NotBlank
    private String address;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @Pattern(regexp = "^\\d{6}$", message = "PIN code must be 6 digits")
    private String pinCode;

    @NotBlank
    private String country;

    @NotBlank
    private String securityQuestion;

    @NotBlank
    @Size(min = 2)
    private String securityAnswer;
}
