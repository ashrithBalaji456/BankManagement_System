package com.bankms.service;

import com.bankms.domain.Transaction;
import com.bankms.dto.SummaryResponse;
import com.bankms.dto.TransactionResponse;
import com.bankms.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactionResponses() {
        return transactionRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SummaryResponse.TransactionSummary> getRecentTransactionSummaries() {
        return transactionRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .map(tx -> new SummaryResponse.TransactionSummary(
                        tx.getId(),
                        tx.getAccount() != null ? tx.getAccount().getAccountNumber() : null,
                        tx.getType(),
                        tx.getAmount() != null ? tx.getAmount().doubleValue() : 0.0
                ))
                .toList();
    }

    public long countAllTransactions() {
        return transactionRepository.count();
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount() != null ? transaction.getAccount().getAccountNumber() : null,
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
