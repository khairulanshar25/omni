package com.omnichannel.service.impl;

import com.omnichannel.model.entity.Account;
import com.omnichannel.model.entity.Account.AccountType;
import com.omnichannel.model.entity.Account.AccountStatus;
import com.omnichannel.repository.AccountRepository;
import com.omnichannel.repository.AccountRepositoryCustom;
import com.omnichannel.service.AccountService;
import com.omnichannel.service.MakerCheckerService;

import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@AllArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    private AccountRepository accountRepository;
    private MakerCheckerService makerCheckerService;
    private AccountRepositoryCustom accountRepositoryCustom;

    @Override
    @Transactional
    public Account createAccount(Account account) {
        log.info("Creating account for user");

        validateAccount(account);

        // Use a new account object to avoid Lombok issues
        Account newAccount = new Account();
        copyAccountData(account, newAccount);

        if (newAccount.getAccountNumber() == null || newAccount.getAccountNumber().trim().isEmpty()) {
            newAccount.setAccountNumber(generateAccountNumber(newAccount.getType()));
        }

        if (!isAccountNumberAvailable(newAccount.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists: " + newAccount.getAccountNumber());
        }

        newAccount.setStatus(AccountStatus.ACTIVE);

        if (newAccount.getBalance() == null) {
            newAccount.setBalance(BigDecimal.ZERO);
        }

        if (newAccount.getAvailableBalance() == null) {
            newAccount.setAvailableBalance(newAccount.getBalance());
        }

        Account savedAccount = accountRepository.save(newAccount);
        log.info("Account created successfully with ID: {}", savedAccount.getId());

        return savedAccount;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> getAccountById(Long id) {
        log.debug("Fetching account by ID: {}", id);
        return accountRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> getAccountByAccountNumber(String accountNumber) {
        log.debug("Fetching account by account number: {}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber);
    }

    @Override
    @Transactional
    public Account updateAccount(Account account) {
        log.info("Updating account: {}", account.getAccountNumber());

        validateAccountForUpdate(account);

        Optional<Account> existingAccount = accountRepository.findById(account.getId());
        if (existingAccount.isEmpty()) {
            throw new IllegalArgumentException("Account not found with ID: " + account.getId());
        }

        Account savedAccount = accountRepository.save(account);
        log.info("Account updated successfully: {}", savedAccount.getAccountNumber());

        return savedAccount;
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        log.info("Deleting account with ID: {}", id);

        Optional<Account> account = accountRepository.findById(id);
        if (account.isEmpty()) {
            throw new IllegalArgumentException("Account not found with ID: " + id);
        }

        accountRepository.deleteById(id);
        log.info("Account deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Account> getAllAccounts(Pageable pageable) {
        log.debug("Fetching all accounts with pagination");
        return accountRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAccountsByUserId(Long userId) {
        log.debug("Fetching accounts by user ID: {}", userId);
        return accountRepository.findByUser_Id(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAccountsByUserIdAndStatus(Long userId, AccountStatus status) {
        log.debug("Fetching accounts by user ID: {} and status: {}", userId, status);
        return accountRepository.findByUser_IdAndStatus(userId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAccountsByType(AccountType accountType) {
        log.debug("Fetching accounts by type: {}", accountType);
        return accountRepository.findByType(accountType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getActiveAccountsByUserId(Long userId) {
        log.debug("Fetching active accounts by user ID: {}", userId);
        return accountRepository.findActiveAccountsByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true, timeout = 5)
    public List<Account> getActiveAccountsByUserIdWithEntityManager(Long userId) {
        log.debug("Fetching active accounts by user ID using EntityManager: {}", userId);
        return accountRepositoryCustom.findActiveAccountsByUserIdWithEntityManager(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> getAccountsByBalanceRange(BigDecimal minBalance, BigDecimal maxBalance) {
        log.debug("Fetching accounts by balance range: {} - {}", minBalance, maxBalance);
        return accountRepository.findByBalanceRange(minBalance, maxBalance);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalBalanceByUserId(Long userId) {
        log.debug("Calculating total balance for user ID: {}", userId);
        BigDecimal total = accountRepository.getTotalBalanceByUserId(userId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public Long countActiveAccountsByType(AccountType accountType) {
        log.debug("Counting active accounts by type: {}", accountType);
        return accountRepository.countActiveAccountsByType(accountType);
    }

    // Status management methods
    @Override
    @Transactional
    public Account activateAccount(Long accountId) {
        return updateAccountStatus(accountId, AccountStatus.ACTIVE);
    }

    @Override
    @Transactional
    public Account deactivateAccount(Long accountId) {
        return updateAccountStatus(accountId, AccountStatus.INACTIVE);
    }

    @Override
    @Transactional
    public Account suspendAccount(Long accountId, String reason) {
        return updateAccountStatus(accountId, AccountStatus.SUSPENDED);
    }

    @Override
    @Transactional
    public Account freezeAccount(Long accountId, String reason) {
        return updateAccountStatus(accountId, AccountStatus.FROZEN);
    }

    @Override
    @Transactional
    public Account unfreezeAccount(Long accountId) {
        return updateAccountStatus(accountId, AccountStatus.ACTIVE);
    }

    private Account updateAccountStatus(Long accountId, AccountStatus newStatus) {
        log.info("Updating account status: {} to: {}", accountId, newStatus);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        account.setStatus(newStatus);

        Account savedAccount = accountRepository.save(account);
        log.info("Account status updated successfully: {}", accountId);

        return savedAccount;
    }

    @Override
    @Transactional
    public Account updateBalance(Long accountId, BigDecimal newBalance) {
        log.info("Updating balance for account: {} to: {}", accountId, newBalance);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }

        account.setBalance(newBalance);
        account.setAvailableBalance(newBalance);

        Account savedAccount = accountRepository.save(account);
        log.info("Balance updated successfully for account: {}", accountId);

        return savedAccount;
    }

    @Override
    @Transactional
    public Account creditAccount(Long accountId, BigDecimal amount, String description) {
        log.info("Crediting account: {} with amount: {}", accountId, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        account.credit(amount);

        Account savedAccount = accountRepository.save(account);
        log.info("Account credited successfully: {} new balance: {}", accountId, savedAccount.getBalance());

        return savedAccount;
    }

    @Override
    @Transactional
    public Account debitAccount(Long accountId, BigDecimal amount, String description) {
        log.info("Debiting account: {} with amount: {}", accountId, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        account.debit(amount);

        Account savedAccount = accountRepository.save(account);
        log.info("Account debited successfully: {} new balance: {}", accountId, savedAccount.getBalance());

        return savedAccount;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasMinimumBalance(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        return account.canDebit(amount);
    }

    @Override
    public String generateAccountNumber(AccountType accountType) {
        String prefix;
        switch (accountType) {
            case SAVINGS:
                prefix = "SAV";
                break;
            case CHECKING:
                prefix = "CHK";
                break;
            case INVESTMENT:
                prefix = "INV";
                break;
            case CREDIT:
                prefix = "CRD";
                break;
            case LOAN:
                prefix = "LON";
                break;
            case FIXED_DEPOSIT:
                prefix = "FD";
                break;
            default:
                prefix = "ACC";
        }

        Random random = new Random();
        long number = 100000000L + random.nextLong(900000000L);
        return prefix + number;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAccountNumberAvailable(String accountNumber) {
        return !accountRepository.existsByAccountNumber(accountNumber);
    }

    // Maker-checker operations
    @Override
    @Transactional
    public String requestAccountCreation(Account account, Long requesterId) {
        log.info("Requesting account creation by requester: {}", requesterId);

        validateAccount(account);

        return makerCheckerService.createRequest(
                "ACCOUNT_CREATE",
                "Account",
                null,
                account,
                requesterId,
                "Create new account: " + account.getType());
    }

    @Override
    @Transactional
    public String requestAccountUpdate(Account account, Long requesterId) {
        log.info("Requesting account update by requester: {}", requesterId);

        validateAccountForUpdate(account);

        return makerCheckerService.createRequest(
                "ACCOUNT_UPDATE",
                "Account",
                account.getId().toString(),
                account,
                requesterId,
                "Update account: " + account.getAccountNumber());
    }

    @Override
    @Transactional
    public String requestAccountDeletion(Long accountId, Long requesterId) {
        log.info("Requesting account deletion by requester: {}", requesterId);

        Optional<Account> account = accountRepository.findById(accountId);
        if (account.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }

        return makerCheckerService.createRequest(
                "ACCOUNT_DELETE",
                "Account",
                accountId.toString(),
                null,
                requesterId,
                "Delete account: " + account.get().getAccountNumber());
    }

    @Override
    @Transactional
    public String requestBalanceUpdate(Long accountId, BigDecimal newBalance, Long requesterId) {
        log.info("Requesting balance update by requester: {}", requesterId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        Account updateRequest = new Account();
        updateRequest.setId(accountId);
        updateRequest.setBalance(newBalance);

        return makerCheckerService.createRequest(
                "ACCOUNT_BALANCE_UPDATE",
                "Account",
                accountId.toString(),
                updateRequest,
                requesterId,
                "Update balance to: " + newBalance + " for account: " + account.getAccountNumber());
    }

    // Validation methods
    @Override
    public void validateAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }

        if (account.getUser() == null) {
            throw new IllegalArgumentException("User is required");
        }

        if (account.getType() == null) {
            throw new IllegalArgumentException("Account type is required");
        }

        if (account.getBalance() != null && account.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
    }

    @Override
    public void validateAccountForUpdate(Account account) {
        validateAccount(account);

        if (account.getId() == null) {
            throw new IllegalArgumentException("Account ID is required for update");
        }
    }

    @Override
    public void validateBalanceOperation(Long accountId, BigDecimal amount, String operation) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID is required");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (operation == null || operation.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation description is required");
        }

        // Check if account exists and is active
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not active: " + account.getStatus());
        }
    }

    // Helper method to copy account data
    private void copyAccountData(Account source, Account target) {
        if (source.getAccountNumber() != null)
            target.setAccountNumber(source.getAccountNumber());
        if (source.getAccountName() != null)
            target.setAccountName(source.getAccountName());
        if (source.getType() != null)
            target.setType(source.getType());
        if (source.getBalance() != null)
            target.setBalance(source.getBalance());
        if (source.getAvailableBalance() != null)
            target.setAvailableBalance(source.getAvailableBalance());
        if (source.getCurrency() != null)
            target.setCurrency(source.getCurrency());
        if (source.getStatus() != null)
            target.setStatus(source.getStatus());
        if (source.getUser() != null)
            target.setUser(source.getUser());
    }
}