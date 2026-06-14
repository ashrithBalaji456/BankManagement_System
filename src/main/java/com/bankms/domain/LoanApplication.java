package com.bankms.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "loan_applications")
@Data
@NoArgsConstructor
public class LoanApplication extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User applicant;

    private BigDecimal amount;

    private Integer tenureMonths;

    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    private String remarks;
}
