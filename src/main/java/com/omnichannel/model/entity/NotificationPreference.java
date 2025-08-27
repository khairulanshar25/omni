package com.omnichannel.model.entity;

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

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannel channel;

    @Column(nullable = false)
    private Boolean enabled;

    @Column(nullable = false)
    private Boolean marketingOptIn;

    @Column(nullable = false)
    private Boolean securityAlerts;

    @Column(nullable = false)
    private Boolean transactionAlerts;

    @Column(nullable = false)
    private Boolean accountAlerts;

    @Column(nullable = false)
    private Boolean portfolioAlerts;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum NotificationType {
        SECURITY, TRANSACTION, ACCOUNT_UPDATE, PORTFOLIO_PERFORMANCE,
        MARKETING, SYSTEM_MAINTENANCE, PAYMENT_DUE, STATEMENT_READY
    }

    public enum NotificationChannel {
        EMAIL, SMS, PUSH_NOTIFICATION, IN_APP, PHONE_CALL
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

    // Constructors
    public NotificationPreference() {
    }

    public NotificationPreference(User user, NotificationType type, NotificationChannel channel) {
        this.user = user;
        this.type = type;
        this.channel = channel;
        this.enabled = true;
        this.marketingOptIn = false;
        this.securityAlerts = true;
        this.transactionAlerts = true;
        this.accountAlerts = true;
        this.portfolioAlerts = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getMarketingOptIn() {
        return marketingOptIn;
    }

    public void setMarketingOptIn(Boolean marketingOptIn) {
        this.marketingOptIn = marketingOptIn;
    }

    public Boolean getSecurityAlerts() {
        return securityAlerts;
    }

    public void setSecurityAlerts(Boolean securityAlerts) {
        this.securityAlerts = securityAlerts;
    }

    public Boolean getTransactionAlerts() {
        return transactionAlerts;
    }

    public void setTransactionAlerts(Boolean transactionAlerts) {
        this.transactionAlerts = transactionAlerts;
    }

    public Boolean getAccountAlerts() {
        return accountAlerts;
    }

    public void setAccountAlerts(Boolean accountAlerts) {
        this.accountAlerts = accountAlerts;
    }

    public Boolean getPortfolioAlerts() {
        return portfolioAlerts;
    }

    public void setPortfolioAlerts(Boolean portfolioAlerts) {
        this.portfolioAlerts = portfolioAlerts;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Utility methods
    public boolean isEnabledForType(NotificationType notificationType) {
        if (!enabled)
            return false;

        switch (notificationType) {
            case SECURITY:
                return securityAlerts;
            case TRANSACTION:
                return transactionAlerts;
            case ACCOUNT_UPDATE:
                return accountAlerts;
            case PORTFOLIO_PERFORMANCE:
                return portfolioAlerts;
            case MARKETING:
                return marketingOptIn;
            default:
                return true;
        }
    }

    @Override
    public String toString() {
        return "NotificationPreference{" +
                "id=" + id +
                ", type=" + type +
                ", channel=" + channel +
                ", enabled=" + enabled +
                ", securityAlerts=" + securityAlerts +
                ", transactionAlerts=" + transactionAlerts +
                ", createdAt=" + createdAt +
                '}';
    }
}