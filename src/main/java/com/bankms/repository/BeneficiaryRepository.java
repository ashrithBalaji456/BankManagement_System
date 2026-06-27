package com.bankms.repository;

import com.bankms.domain.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByOwnerUsernameOrderByCreatedAtDesc(String username);

    Optional<Beneficiary> findByIdAndOwnerUsername(Long id, String username);

    boolean existsByOwnerUsernameAndBeneficiaryAccountAccountNumber(String username, String accountNumber);
}
