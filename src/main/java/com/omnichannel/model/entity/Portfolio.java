package com.omnichannel.model.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
@Table(name = "portfolios")
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String portfolioName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PortfolioType type;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal totalValue;

    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal totalCost;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalGainLoss;

    @Column(precision = 5, scale = 2)
    private BigDecimal performancePercentage;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PortfolioStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PortfolioType {
        EQUITY, BONDS, MUTUAL_FUNDS, ETF, MIXED, RETIREMENT, SAVINGS
    }

    public enum PortfolioStatus {
        ACTIVE, INACTIVE, SUSPENDED, CLOSED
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
        return status == PortfolioStatus.ACTIVE;
    }

    public void calculatePerformance() {
        if (totalCost.compareTo(BigDecimal.ZERO) > 0) {
            this.totalGainLoss = totalValue.subtract(totalCost);
            this.performancePercentage = totalGainLoss.divide(totalCost, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
    }
}