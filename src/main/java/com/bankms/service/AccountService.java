package com.bankms.service;

import com.bankms.domain.Account;
import com.bankms.domain.Beneficiary;
import com.bankms.domain.Transaction;
import com.bankms.domain.User;
import com.bankms.dto.AccountRequest;
import com.bankms.dto.BeneficiaryResponse;
import com.bankms.dto.TransferRequest;
import com.bankms.repository.AccountRepository;
import com.bankms.repository.BeneficiaryRepository;
import com.bankms.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional
    public Account createAccount(AccountRequest request, String username) {
        User owner = authService.findByUsername(username);
        String accountNumber = generateAccountNumber();
        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountType(normalizeAccountType(request.getAccountType()));
        String holderName = owner.getFullName();
        account.setAccountHolder(holderName == null || holderName.isBlank() ? owner.getUsername() : holderName.trim());
        account.setPin(passwordEncoder.encode(request.getPin()));
        account.setBalance(request.getInitialDeposit());
        account.setActive(true);
        account.setOwner(owner);
        Account saved = accountRepository.save(account);
        transactionRepository.save(buildTransaction(saved, "OPENING", request.getInitialDeposit(), "Account opened"));
        notificationService.createNotification(owner, "Account Creation Email", "Account " + saved.getAccountNumber() + " was created successfully.");
        auditService.record(owner, "ACCOUNT_CREATE", "SUCCESS", saved.getAccountNumber());
        return saved;
    }

    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount, String username) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        verifyAccess(account, username);
        verifyActiveAccount(account);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        account.setBalance(account.getBalance().add(amount));
        Transaction transaction = buildTransaction(account, "DEPOSIT", amount, "Deposit");
        accountRepository.save(account);
        transactionRepository.save(transaction);
        notificationService.createNotification(account.getOwner(), "Deposit Successful", "Deposit of " + amount + " completed for " + accountNumber + ".");
        auditService.record(account.getOwner(), "DEPOSIT", "SUCCESS", accountNumber + " amount " + amount);
        return account;
    }

    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount, String pin, String username) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        verifyAccess(account, username);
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
        notificationService.createNotification(account.getOwner(), "Withdrawal Successful", "Withdrawal of " + amount + " completed for " + accountNumber + ".");
        auditService.record(account.getOwner(), "WITHDRAW", "SUCCESS", accountNumber + " amount " + amount);
        return account;
    }

    @Transactional
    public Account transfer(TransferRequest request, String username) {
        Account from = findByAccountNumber(request.getFromAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account to = findByAccountNumber(request.getToAccount())
                .orElseThrow(() -> new IllegalArgumentException("Target account not found"));
        verifyAccess(from, username);
        if (!beneficiaryRepository.existsByOwnerUsernameAndBeneficiaryAccountAccountNumber(username, to.getAccountNumber())) {
            throw new IllegalArgumentException("Add this account as a beneficiary before transferring funds");
        }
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
        notificationService.createNotification(from.getOwner(), "Transfer Successful", "Transfer of " + amount + " to " + to.getAccountNumber() + " completed.");
        notificationService.createNotification(to.getOwner(), "Transfer Confirmation Email", "Credit of " + amount + " received from " + from.getAccountNumber() + ".");
        auditService.record(from.getOwner(), "TRANSFER", "SUCCESS", from.getAccountNumber() + " to " + to.getAccountNumber() + " amount " + amount);
        return from;
    }

    @Transactional
    public Account changeStatus(String accountNumber, boolean active, String username) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        User actor = authService.findByUsername(username);
        if (!isAdmin(actor)) {
            throw new IllegalArgumentException("Only admins can freeze or unfreeze accounts");
        }
        account.setActive(active);
        Account saved = accountRepository.save(account);
        notificationService.createNotification(account.getOwner(), active ? "Account Unfrozen" : "Account Frozen",
                "Account " + accountNumber + " is now " + (active ? "active" : "frozen") + ".");
        auditService.record(actor, active ? "ACCOUNT_UNFREEZE" : "ACCOUNT_FREEZE", "SUCCESS", accountNumber);
        return saved;
    }

    public List<Account> getAccountsForUser(String username) {
        User user = authService.findByUsername(username);
        if (isAdmin(user)) {
            return accountRepository.findAll();
        }
        return accountRepository.findByOwnerUsernameOrderByIdDesc(username);
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public Account getAccountForUser(String accountNumber, String username) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        verifyAccess(account, username);
        return account;
    }

    public List<Transaction> getTransactionsByAccountNumber(String accountNumber, String username) {
        Account account = getAccountForUser(accountNumber, username);
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());
    }

    public List<Transaction> getTransactionsForUser(String username) {
        User user = authService.findByUsername(username);
        if (isAdmin(user)) {
            return transactionRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .toList();
        }
        return transactionRepository.findByAccountOwnerUsernameOrderByCreatedAtDesc(username);
    }

    public List<Transaction> getTransactions(Long accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    public Account getAccountStatement(String accountNumber, String pin, String username) {
        Account account = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        verifyAccess(account, username);
        validateAccountPin(account, pin);
        return account;
    }

    @Transactional
    public BeneficiaryResponse addBeneficiary(String username, String accountNumber, String nickname) {
        User owner = authService.findByUsername(username);
        Account beneficiaryAccount = findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary account not found"));
        if (beneficiaryAccount.getOwner() != null && beneficiaryAccount.getOwner().getUsername().equals(username)) {
            throw new IllegalArgumentException("You cannot add your own account as a beneficiary");
        }
        if (beneficiaryRepository.existsByOwnerUsernameAndBeneficiaryAccountAccountNumber(username, accountNumber)) {
            throw new IllegalArgumentException("Beneficiary already exists");
        }
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setOwner(owner);
        beneficiary.setBeneficiaryAccount(beneficiaryAccount);
        beneficiary.setNickname(nickname);
        Beneficiary saved = beneficiaryRepository.save(beneficiary);
        auditService.record(owner, "BENEFICIARY_ADD", "SUCCESS", accountNumber);
        return toBeneficiaryResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getBeneficiaries(String username) {
        return beneficiaryRepository.findByOwnerUsernameOrderByCreatedAtDesc(username).stream()
                .map(this::toBeneficiaryResponse)
                .toList();
    }

    @Transactional
    public void deleteBeneficiary(String username, Long id) {
        Beneficiary beneficiary = beneficiaryRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary not found"));
        beneficiaryRepository.delete(beneficiary);
        auditService.record(beneficiary.getOwner(), "BENEFICIARY_DELETE", "SUCCESS", beneficiary.getBeneficiaryAccount().getAccountNumber());
    }

    public long countAllAccounts() {
        return accountRepository.count();
    }

    public long countActiveAccounts() {
        return accountRepository.countByActive(true);
    }

    public long countFrozenAccounts() {
        return accountRepository.countByActive(false);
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
        int year = Year.now().getValue();
        String accountNumber;
        long next = accountRepository.count() + 1;
        do {
            accountNumber = "ACC" + year + String.format("%06d", next++);
        } while (accountRepository.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }

    private void verifyAccess(Account account, String username) {
        User user = authService.findByUsername(username);
        if (isAdmin(user)) {
            return;
        }
        if (account.getOwner() == null || !username.equals(account.getOwner().getUsername())) {
            throw new IllegalArgumentException("You do not have access to this account");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRoles().stream().anyMatch(role -> "ADMIN".equals(role.getName()));
    }

    private String normalizeAccountType(String accountType) {
        String normalized = accountType == null ? "" : accountType.trim().toUpperCase();
        return switch (normalized) {
            case "SAVINGS", "SAVINGS ACCOUNT" -> "SAVINGS";
            case "CURRENT", "CURRENT ACCOUNT" -> "CURRENT";
            case "FIXED_DEPOSIT", "FIXED DEPOSIT", "FIXED DEPOSIT ACCOUNT" -> "FIXED_DEPOSIT";
            default -> throw new IllegalArgumentException("Unsupported account type");
        };
    }

    private BeneficiaryResponse toBeneficiaryResponse(Beneficiary beneficiary) {
        Account account = beneficiary.getBeneficiaryAccount();
        return new BeneficiaryResponse(
                beneficiary.getId(),
                account.getAccountNumber(),
                account.getAccountHolder(),
                account.getAccountType(),
                beneficiary.getNickname()
        );
    }
}
