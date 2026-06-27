package com.bankms.repository;

import com.bankms.domain.Transaction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Override
    @EntityGraph(attributePaths = "account")
    List<Transaction> findAll();

    @EntityGraph(attributePaths = "account")
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    @EntityGraph(attributePaths = "account")
    List<Transaction> findByAccountOwnerUsernameOrderByCreatedAtDesc(String username);
}
