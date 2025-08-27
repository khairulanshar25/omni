package com.omnichannel.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.omnichannel.model.entity.Account;
import com.omnichannel.model.entity.Account.AccountStatus;
import com.omnichannel.model.entity.Account.AccountType;
import com.omnichannel.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/accounts")
@Tag(name = "Account Management", description = "Operations for managing bank accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Basic CRUD operations
    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody Account account) {
        try {
            Account createdAccount = accountService.createAccount(account);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        Optional<Account> account = accountService.getAccountById(id);
        return account.map(a -> ResponseEntity.ok(a))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/accountNumber/{accountNumber}")
    public ResponseEntity<Account> getAccountByAccountNumber(@PathVariable String accountNumber) {
        Optional<Account> account = accountService.getAccountByAccountNumber(accountNumber);
        return account.map(a -> ResponseEntity.ok(a))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(@PathVariable Long id, @Valid @RequestBody Account account) {
        try {
            account.setId(id);
            Account updatedAccount = accountService.updateAccount(account);
            return ResponseEntity.ok(updatedAccount);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        try {
            accountService.deleteAccount(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Get all accounts", description = "Retrieve a paginated list of all accounts")
    @GetMapping
    public ResponseEntity<Page<Account>> getAllAccounts(Pageable pageable) {
        Page<Account> accounts = accountService.getAllAccounts(pageable);
        return ResponseEntity.ok(accounts);
    }

    // Business logic methods
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Account>> getAccountsByUserId(@PathVariable Long userId) {
        List<Account> accounts = accountService.getAccountsByUserId(userId);
        return ResponseEntity.ok(accounts);
    }

    // Business logic methods
    @GetMapping("/user/custom/{userId}")
    public ResponseEntity<List<Account>> getAccountsByUserIdWithEntityManager(@PathVariable Long userId) {
        List<Account> accounts = accountService.getActiveAccountsByUserIdWithEntityManager(userId);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<Account>> getAccountsByUserIdAndStatus(@PathVariable Long userId,
            @PathVariable AccountStatus status) {
        List<Account> accounts = accountService.getAccountsByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/type/{accountType}")
    public ResponseEntity<List<Account>> getAccountsByType(@PathVariable AccountType accountType) {
        List<Account> accounts = accountService.getAccountsByType(accountType);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<Account>> getActiveAccountsByUserId(@PathVariable Long userId) {
        List<Account> accounts = accountService.getActiveAccountsByUserId(userId);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/balance-range")
    public ResponseEntity<List<Account>> getAccountsByBalanceRange(@RequestParam BigDecimal minBalance,
            @RequestParam BigDecimal maxBalance) {
        List<Account> accounts = accountService.getAccountsByBalanceRange(minBalance, maxBalance);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/user/{userId}/total-balance")
    public ResponseEntity<BigDecimal> getTotalBalanceByUserId(@PathVariable Long userId) {
        BigDecimal totalBalance = accountService.getTotalBalanceByUserId(userId);
        return ResponseEntity.ok(totalBalance);
    }

    @GetMapping("/count/active/type/{accountType}")
    public ResponseEntity<Long> countActiveAccountsByType(@PathVariable AccountType accountType) {
        Long count = accountService.countActiveAccountsByType(accountType);
        return ResponseEntity.ok(count);
    }

    // Account management operations
    @PutMapping("/{id}/activate")
    public ResponseEntity<Account> activateAccount(@PathVariable Long id) {
        try {
            Account account = accountService.activateAccount(id);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Account> deactivateAccount(@PathVariable Long id) {
        try {
            Account account = accountService.deactivateAccount(id);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<Account> suspendAccount(@PathVariable Long id, @RequestParam String reason) {
        try {
            Account account = accountService.suspendAccount(id, reason);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/freeze")
    public ResponseEntity<Account> freezeAccount(@PathVariable Long id, @RequestParam String reason) {
        try {
            Account account = accountService.freezeAccount(id, reason);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/unfreeze")
    public ResponseEntity<Account> unfreezeAccount(@PathVariable Long id) {
        try {
            Account account = accountService.unfreezeAccount(id);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Balance operations
    @PutMapping("/{id}/balance")
    public ResponseEntity<Account> updateBalance(@PathVariable Long id, @RequestParam BigDecimal newBalance) {
        try {
            Account account = accountService.updateBalance(id, newBalance);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/credit")
    public ResponseEntity<Account> creditAccount(@PathVariable Long id, @RequestParam BigDecimal amount,
            @RequestParam String description) {
        try {
            Account account = accountService.creditAccount(id, amount, description);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/debit")
    public ResponseEntity<Account> debitAccount(@PathVariable Long id, @RequestParam BigDecimal amount,
            @RequestParam String description) {
        try {
            Account account = accountService.debitAccount(id, amount, description);
            return ResponseEntity.ok(account);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/minimum-balance")
    public ResponseEntity<Boolean> hasMinimumBalance(@PathVariable Long id, @RequestParam BigDecimal amount) {
        boolean hasMinimum = accountService.hasMinimumBalance(id, amount);
        return ResponseEntity.ok(hasMinimum);
    }

    // Account number generation
    @PostMapping("/generate-number/{accountType}")
    public ResponseEntity<String> generateAccountNumber(@PathVariable AccountType accountType) {
        String accountNumber = accountService.generateAccountNumber(accountType);
        return ResponseEntity.ok(accountNumber);
    }

    @GetMapping("/accountNumber/{accountNumber}/available")
    public ResponseEntity<Boolean> isAccountNumberAvailable(@PathVariable String accountNumber) {
        boolean available = accountService.isAccountNumberAvailable(accountNumber);
        return ResponseEntity.ok(available);
    }

    // Maker-checker operations
    @PostMapping("/requests")
    public ResponseEntity<String> requestAccountCreation(@Valid @RequestBody Account account,
            @RequestParam Long requesterId) {
        try {
            String requestId = accountService.requestAccountCreation(account, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/requests")
    public ResponseEntity<String> requestAccountUpdate(@PathVariable Long id, @Valid @RequestBody Account account,
            @RequestParam Long requesterId) {
        try {
            account.setId(id);
            String requestId = accountService.requestAccountUpdate(account, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}/requests")
    public ResponseEntity<String> requestAccountDeletion(@PathVariable Long id, @RequestParam Long requesterId) {
        try {
            String requestId = accountService.requestAccountDeletion(id, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/balance/requests")
    public ResponseEntity<String> requestBalanceUpdate(@PathVariable Long id, @RequestParam BigDecimal newBalance,
            @RequestParam Long requesterId) {
        try {
            String requestId = accountService.requestBalanceUpdate(id, newBalance, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}