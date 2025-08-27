package com.omnichannel.service;

import com.omnichannel.model.entity.Account;
import com.omnichannel.model.entity.Account.AccountType;
import com.omnichannel.model.entity.Account.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountService {

    // Basic CRUD operations
    Account createAccount(Account account);

    Optional<Account> getAccountById(Long id);

    Optional<Account> getAccountByAccountNumber(String accountNumber);

    Account updateAccount(Account account);

    void deleteAccount(Long id);

    Page<Account> getAllAccounts(Pageable pageable);

    // Business logic methods
    List<Account> getAccountsByUserId(Long userId);

    List<Account> getAccountsByUserIdAndStatus(Long userId, AccountStatus status);

    List<Account> getAccountsByType(AccountType accountType);

    List<Account> getActiveAccountsByUserId(Long userId);

    List<Account> getActiveAccountsByUserIdWithEntityManager(Long userId);

    List<Account> getAccountsByBalanceRange(BigDecimal minBalance, BigDecimal maxBalance);

    BigDecimal getTotalBalanceByUserId(Long userId);

    Long countActiveAccountsByType(AccountType accountType);

    // Account management operations
    Account activateAccount(Long accountId);

    Account deactivateAccount(Long accountId);

    Account suspendAccount(Long accountId, String reason);

    Account freezeAccount(Long accountId, String reason);

    Account unfreezeAccount(Long accountId);

    // Balance operations
    Account updateBalance(Long accountId, BigDecimal newBalance);

    Account creditAccount(Long accountId, BigDecimal amount, String description);

    Account debitAccount(Long accountId, BigDecimal amount, String description);

    boolean hasMinimumBalance(Long accountId, BigDecimal amount);

    // Account number generation
    String generateAccountNumber(AccountType accountType);

    boolean isAccountNumberAvailable(String accountNumber);

    // Maker-checker operations
    String requestAccountCreation(Account account, Long requesterId);

    String requestAccountUpdate(Account account, Long requesterId);

    String requestAccountDeletion(Long accountId, Long requesterId);

    String requestBalanceUpdate(Long accountId, BigDecimal newBalance, Long requesterId);

    // Validation methods
    void validateAccount(Account account);

    void validateAccountForUpdate(Account account);

    void validateBalanceOperation(Long accountId, BigDecimal amount, String operation);
}