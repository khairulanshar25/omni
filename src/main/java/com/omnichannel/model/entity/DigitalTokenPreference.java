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
@Table(name = "digital_token_preferences")
public class DigitalTokenPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TokenType tokenType;

    @Column(nullable = false)
    private Boolean enabled;

    @Column(nullable = false)
    private Boolean defaultToken;

    @Column(columnDefinition = "TEXT")
    private String deviceId;

    @Column(columnDefinition = "TEXT")
    private String tokenIdentifier;

    @Column(name = "last_used")
    private LocalDateTime lastUsed;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TokenStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum TokenType {
        HARDWARE_TOKEN, SOFTWARE_TOKEN, SMS_TOKEN, EMAIL_TOKEN,
        PUSH_NOTIFICATION, BIOMETRIC_FINGERPRINT, BIOMETRIC_FACE,
        BIOMETRIC_VOICE, QR_CODE, NFC_TOKEN
    }

    public enum TokenStatus {
        ACTIVE, INACTIVE, EXPIRED, REVOKED, SUSPENDED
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
    public DigitalTokenPreference() {
    }

    public DigitalTokenPreference(User user, TokenType tokenType, String deviceId) {
        this.user = user;
        this.tokenType = tokenType;
        this.deviceId = deviceId;
        this.enabled = true;
        this.defaultToken = false;
        this.status = TokenStatus.ACTIVE;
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

    public TokenType getTokenType() {
        return tokenType;
    }

    public void setTokenType(TokenType tokenType) {
        this.tokenType = tokenType;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getDefaultToken() {
        return defaultToken;
    }

    public void setDefaultToken(Boolean defaultToken) {
        this.defaultToken = defaultToken;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getTokenIdentifier() {
        return tokenIdentifier;
    }

    public void setTokenIdentifier(String tokenIdentifier) {
        this.tokenIdentifier = tokenIdentifier;
    }

    public LocalDateTime getLastUsed() {
        return lastUsed;
    }

    public void setLastUsed(LocalDateTime lastUsed) {
        this.lastUsed = lastUsed;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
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
    public boolean isActive() {
        return enabled && status == TokenStatus.ACTIVE &&
                (expiresAt == null || expiresAt.isAfter(LocalDateTime.now()));
    }

    public boolean isBiometric() {
        return tokenType == TokenType.BIOMETRIC_FINGERPRINT ||
                tokenType == TokenType.BIOMETRIC_FACE ||
                tokenType == TokenType.BIOMETRIC_VOICE;
    }

    public void markAsUsed() {
        this.lastUsed = LocalDateTime.now();
    }

    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    @Override
    public String toString() {
        return "DigitalTokenPreference{" +
                "id=" + id +
                ", tokenType=" + tokenType +
                ", enabled=" + enabled +
                ", defaultToken=" + defaultToken +
                ", status=" + status +
                ", lastUsed=" + lastUsed +
                ", expiresAt=" + expiresAt +
                ", createdAt=" + createdAt +
                '}';
    }
}