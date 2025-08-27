package com.omnichannel.repository;

import com.omnichannel.model.entity.Account;
import com.omnichannel.model.entity.Account.AccountType;
import com.omnichannel.model.entity.Account.AccountStatus;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>, AccountRepositoryCustom {

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByUser_Id(Long userId);

    List<Account> findByUser_IdAndStatus(Long userId, AccountStatus status);

    List<Account> findByType(AccountType accountType);

    List<Account> findByStatus(AccountStatus status);

    List<Account> findByUser_IdAndType(Long userId, AccountType accountType);

    boolean existsByAccountNumber(String accountNumber);

    @QueryHints(@QueryHint(name = "javax.persistence.query.timeout", value = "10000")) // 10 seconds timeout
    @Query("SELECT a FROM Account a WHERE a.user.id = :userId AND a.status = 'ACTIVE'")
    List<Account> findActiveAccountsByUserId(@Param("userId") Long userId);

    @Query("SELECT a FROM Account a WHERE a.balance >= :minBalance AND a.balance <= :maxBalance")
    List<Account> findByBalanceRange(@Param("minBalance") BigDecimal minBalance,
            @Param("maxBalance") BigDecimal maxBalance);

    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.user.id = :userId AND a.status = 'ACTIVE'")
    BigDecimal getTotalBalanceByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Account a WHERE a.type = :accountType AND a.status = 'ACTIVE'")
    Long countActiveAccountsByType(@Param("accountType") AccountType accountType);
}