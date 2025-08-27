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
@Table(name = "login_preferences")
public class LoginPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthenticationMethod primaryMethod;

    @Enumerated(EnumType.STRING)
    private AuthenticationMethod secondaryMethod;

    @Column(nullable = false)
    private Boolean twoFactorEnabled;

    @Column(nullable = false)
    private Boolean biometricEnabled;

    @Column(nullable = false)
    private Boolean rememberDevice;

    @Column(nullable = false)
    private Integer sessionTimeoutMinutes;

    @Column(nullable = false)
    private Boolean requirePasswordChange;

    @Column(name = "password_expires_at")
    private LocalDateTime passwordExpiresAt;

    @Column(name = "last_password_change")
    private LocalDateTime lastPasswordChange;

    @Column(nullable = false)
    private Integer maxLoginAttempts;

    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum AuthenticationMethod {
        USERNAME_PASSWORD, EMAIL_PASSWORD, PHONE_PASSWORD,
        TOUCH_ID, FACE_ID, FINGERPRINT, VOICE_RECOGNITION,
        SMS_OTP, EMAIL_OTP, HARDWARE_TOKEN, SOFTWARE_TOKEN,
        QR_CODE, SOCIAL_LOGIN, CERTIFICATE_BASED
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
    public LoginPreference() {
    }

    public LoginPreference(User user, AuthenticationMethod primaryMethod) {
        this.user = user;
        this.primaryMethod = primaryMethod;
        this.twoFactorEnabled = false;
        this.biometricEnabled = false;
        this.rememberDevice = false;
        this.sessionTimeoutMinutes = 30;
        this.requirePasswordChange = false;
        this.maxLoginAttempts = 5;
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

    public AuthenticationMethod getPrimaryMethod() {
        return primaryMethod;
    }

    public void setPrimaryMethod(AuthenticationMethod primaryMethod) {
        this.primaryMethod = primaryMethod;
    }

    public AuthenticationMethod getSecondaryMethod() {
        return secondaryMethod;
    }

    public void setSecondaryMethod(AuthenticationMethod secondaryMethod) {
        this.secondaryMethod = secondaryMethod;
    }

    public Boolean getTwoFactorEnabled() {
        return twoFactorEnabled;
    }

    public void setTwoFactorEnabled(Boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }

    public Boolean getBiometricEnabled() {
        return biometricEnabled;
    }

    public void setBiometricEnabled(Boolean biometricEnabled) {
        this.biometricEnabled = biometricEnabled;
    }

    public Boolean getRememberDevice() {
        return rememberDevice;
    }

    public void setRememberDevice(Boolean rememberDevice) {
        this.rememberDevice = rememberDevice;
    }

    public Integer getSessionTimeoutMinutes() {
        return sessionTimeoutMinutes;
    }

    public void setSessionTimeoutMinutes(Integer sessionTimeoutMinutes) {
        this.sessionTimeoutMinutes = sessionTimeoutMinutes;
    }

    public Boolean getRequirePasswordChange() {
        return requirePasswordChange;
    }

    public void setRequirePasswordChange(Boolean requirePasswordChange) {
        this.requirePasswordChange = requirePasswordChange;
    }

    public LocalDateTime getPasswordExpiresAt() {
        return passwordExpiresAt;
    }

    public void setPasswordExpiresAt(LocalDateTime passwordExpiresAt) {
        this.passwordExpiresAt = passwordExpiresAt;
    }

    public LocalDateTime getLastPasswordChange() {
        return lastPasswordChange;
    }

    public void setLastPasswordChange(LocalDateTime lastPasswordChange) {
        this.lastPasswordChange = lastPasswordChange;
    }

    public Integer getMaxLoginAttempts() {
        return maxLoginAttempts;
    }

    public void setMaxLoginAttempts(Integer maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public LocalDateTime getAccountLockedUntil() {
        return accountLockedUntil;
    }

    public void setAccountLockedUntil(LocalDateTime accountLockedUntil) {
        this.accountLockedUntil = accountLockedUntil;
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
    public boolean isAccountLocked() {
        return accountLockedUntil != null && accountLockedUntil.isAfter(LocalDateTime.now());
    }

    public boolean isPasswordExpired() {
        return passwordExpiresAt != null && passwordExpiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isBiometricMethod(AuthenticationMethod method) {
        return method == AuthenticationMethod.TOUCH_ID ||
                method == AuthenticationMethod.FACE_ID ||
                method == AuthenticationMethod.FINGERPRINT ||
                method == AuthenticationMethod.VOICE_RECOGNITION;
    }

    public boolean requiresPhysicalDevice() {
        return isBiometricMethod(primaryMethod) ||
                (secondaryMethod != null && isBiometricMethod(secondaryMethod));
    }

    public void lockAccount(int lockDurationMinutes) {
        this.accountLockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
    }

    public void unlockAccount() {
        this.accountLockedUntil = null;
    }

    @Override
    public String toString() {
        return "LoginPreference{" +
                "id=" + id +
                ", primaryMethod=" + primaryMethod +
                ", secondaryMethod=" + secondaryMethod +
                ", twoFactorEnabled=" + twoFactorEnabled +
                ", biometricEnabled=" + biometricEnabled +
                ", sessionTimeoutMinutes=" + sessionTimeoutMinutes +
                ", accountLockedUntil=" + accountLockedUntil +
                ", createdAt=" + createdAt +
                '}';
    }
}