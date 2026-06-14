package com.bankms.service;

import com.bankms.domain.Account;
import com.bankms.domain.Transaction;
import com.bankms.dto.AccountRequest;
import com.bankms.dto.TransferRequest;
import com.bankms.repository.AccountRepository;
import com.bankms.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public Account createAccount(AccountRequest request) {
        String accountNumber = generateAccountNumber();
        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountType(request.getAccountType());
        account.setAccountHolder(request.getAccountHolder());
        account.setPin(passwordEncoder.encode(request.getPin()));
        account.setBalance(request.getInitialDeposit());
        account.setActive(true);
        return accountRepository.save(account);
    }

    public Account deposit(String accountNumber, BigDecimal amount) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        verifyActiveAccount(account);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        account.setBalance(account.getBalance().add(amount));
        Transaction transaction = buildTransaction(account, "DEPOSIT", amount, "Deposit");
        accountRepository.save(account);
        transactionRepository.save(transaction);
        return account;
    }

    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount, String pin) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        verifyActiveAccount(account);
        validateAccountPin(account, pin);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        account.setBalance(account.getBalance().subtract(amount));
        Transaction transaction = buildTransaction(account, "WITHDRAW", amount.negate(), "Withdrawal");
        accountRepository.save(account);
        transactionRepository.save(transaction);
        return account;
    }

    @Transactional
    public Account transfer(TransferRequest request) {
        Account from = findByAccountNumber(request.getFromAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account to = findByAccountNumber(request.getToAccount())
                .orElseThrow(() -> new IllegalArgumentException("Target account not found"));
        verifyActiveAccount(from);
        verifyActiveAccount(to);
        validateAccountPin(from, request.getPin());
        BigDecimal amount = request.getAmount();
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        transactionRepository.save(buildTransaction(from, "TRANSFER OUT", amount.negate(), "Transfer to " + to.getAccountNumber()));
        transactionRepository.save(buildTransaction(to, "TRANSFER IN", amount, "Transfer from " + from.getAccountNumber()));
        accountRepository.save(from);
        accountRepository.save(to);
        return from;
    }

    @Transactional
    public Account changeStatus(String accountNumber, boolean active, String pin) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        validateAccountPin(account, pin);
        account.setActive(active);
        return accountRepository.save(account);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
        return findByAccountNumber(accountNumber)
                .map(account -> transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    public List<Transaction> getTransactions(Long accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    public Account getAccountStatement(String accountNumber, String pin) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        validateAccountPin(account, pin);
        return account;
    }

    private Transaction buildTransaction(Account account, String type, BigDecimal amount, String description) {
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setDescription(description);
        return transaction;
    }

    private void validateAccountPin(Account account, String pin) {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be a 4-digit number");
        }
        if (!passwordEncoder.matches(pin, account.getPin())) {
            throw new IllegalArgumentException("Invalid PIN");
        }
    }

    private void verifyActiveAccount(Account account) {
        if (!account.isActive()) {
            throw new IllegalArgumentException("Account is frozen");
        }
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "ACC" + ThreadLocalRandom.current().nextInt(100000, 1000000);
        } while (accountRepository.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }
}
