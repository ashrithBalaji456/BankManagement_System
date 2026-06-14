package com.bankms.service;

import com.bankms.domain.LoanApplication;
import com.bankms.domain.User;
import com.bankms.repository.LoanApplicationRepository;
import com.bankms.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanService {
    private final LoanApplicationRepository loanRepo;
    private final UserRepository userRepository;

    public LoanService(LoanApplicationRepository loanRepo, UserRepository userRepository) {
        this.loanRepo = loanRepo;
        this.userRepository = userRepository;
    }

    public LoanApplication apply(Long userId, BigDecimal amount, Integer tenureMonths) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        LoanApplication la = new LoanApplication();
        la.setApplicant(user);
        la.setAmount(amount);
        la.setTenureMonths(tenureMonths);
        la.setStatus("PENDING");
        return loanRepo.save(la);
    }

    public List<LoanApplication> listPending() {
        return loanRepo.findByStatus("PENDING");
    }

    public LoanApplication approve(Long id, String approver) {
        LoanApplication la = loanRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        la.setStatus("APPROVED");
        la.setRemarks("Approved by " + approver);
        return loanRepo.save(la);
    }

    public LoanApplication reject(Long id, String approver, String remarks) {
        LoanApplication la = loanRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        la.setStatus("REJECTED");
        la.setRemarks((remarks == null ? "Rejected by " + approver : remarks));
        return loanRepo.save(la);
    }
}
