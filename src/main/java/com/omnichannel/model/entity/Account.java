package com.omnichannel.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, exclude = { "user" })
@ToString(exclude = { "user" })
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal balance;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal availableBalance;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum AccountType {
        SAVINGS, CHECKING, INVESTMENT, CREDIT, LOAN, FIXED_DEPOSIT
    }

    public enum AccountStatus {
        ACTIVE, INACTIVE, SUSPENDED, CLOSED, FROZEN
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Utility methods
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    public boolean canDebit(BigDecimal amount) {
        return isActive() && availableBalance.compareTo(amount) >= 0;
    }

    public void debit(BigDecimal amount) {
        if (canDebit(amount)) {
            this.balance = this.balance.subtract(amount);
            this.availableBalance = this.availableBalance.subtract(amount);
        } else {
            throw new IllegalArgumentException("Insufficient funds or account not active");
        }
    }

    public void credit(BigDecimal amount) {
        if (isActive()) {
            this.balance = this.balance.add(amount);
            this.availableBalance = this.availableBalance.add(amount);
        } else {
            throw new IllegalArgumentException("Account not active");
        }
    }
}