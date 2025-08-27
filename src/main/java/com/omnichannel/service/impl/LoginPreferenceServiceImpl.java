package com.omnichannel.service.impl;

import com.omnichannel.model.entity.LoginPreference;
import com.omnichannel.model.entity.LoginPreference.AuthenticationMethod;
import com.omnichannel.repository.LoginPreferenceRepository;
import com.omnichannel.repository.UserRepository;
import com.omnichannel.service.LoginPreferenceService;
import com.omnichannel.service.MakerCheckerService;

import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Transactional
public class LoginPreferenceServiceImpl implements LoginPreferenceService {

    private static final Logger log = LoggerFactory.getLogger(LoginPreferenceServiceImpl.class);

    private LoginPreferenceRepository loginPreferenceRepository;
    private MakerCheckerService makerCheckerService;

    @Override
    @Transactional
    public LoginPreference createLoginPreference(LoginPreference preference) {
        log.info("Creating login preference for user ID: {}", preference.getUser().getId());

        validateLoginPreference(preference);

        preference.setCreatedAt(LocalDateTime.now());
        preference.setUpdatedAt(LocalDateTime.now());

        if (preference.getTwoFactorEnabled() == null) {
            preference.setTwoFactorEnabled(false);
        }

        if (preference.getBiometricEnabled() == null) {
            preference.setBiometricEnabled(false);
        }

        if (preference.getSessionTimeoutMinutes() == null) {
            preference.setSessionTimeoutMinutes(30); // Default 30 minutes
        }

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Login preference created successfully with ID: {}", savedPreference.getId());

        return savedPreference;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoginPreference> getLoginPreferenceById(Long id) {
        log.debug("Fetching login preference by ID: {}", id);
        return loginPreferenceRepository.findById(id);
    }

    @Override
    @Transactional
    public LoginPreference updateLoginPreference(LoginPreference preference) {
        log.info("Updating login preference: {}", preference.getId());

        validateLoginPreferenceForUpdate(preference);

        Optional<LoginPreference> existingPreference = loginPreferenceRepository.findById(preference.getId());
        if (existingPreference.isEmpty()) {
            throw new IllegalArgumentException("Login preference not found with ID: " + preference.getId());
        }

        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Login preference updated successfully: {}", savedPreference.getId());

        return savedPreference;
    }

    @Override
    @Transactional
    public void deleteLoginPreference(Long id) {
        log.info("Deleting login preference with ID: {}", id);

        Optional<LoginPreference> preference = loginPreferenceRepository.findById(id);
        if (preference.isEmpty()) {
            throw new IllegalArgumentException("Login preference not found with ID: " + id);
        }

        loginPreferenceRepository.deleteById(id);
        log.info("Login preference deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoginPreference> getAllLoginPreferences(Pageable pageable) {
        log.debug("Fetching all login preferences with pagination");
        return loginPreferenceRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginPreference> getLoginPreferencesByUserId(Long userId) {
        log.debug("Fetching login preferences by user ID: {}", userId);
        Optional<LoginPreference> preference = loginPreferenceRepository.findByUser_Id(userId);
        return preference.map(List::of).orElse(List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginPreference> getLoginPreferencesByMethod(AuthenticationMethod authMethod) {
        log.debug("Fetching login preferences by authentication method: {}", authMethod);
        return loginPreferenceRepository.findByPrimaryMethodOrSecondaryMethod(authMethod, authMethod);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginPreference> getEnabledBiometricPreferencesByUserId(Long userId) {
        log.debug("Fetching enabled biometric preferences by user ID: {}", userId);
        return loginPreferenceRepository.findByUser_IdAndBiometricEnabled(userId, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoginPreference> getLoginPreferenceByUserIdAndMethod(Long userId, AuthenticationMethod authMethod) {
        log.debug("Fetching login preference by user ID: {} and method: {}", userId, authMethod);
        return loginPreferenceRepository.findByUser_IdAndPrimaryMethod(userId, authMethod);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countEnabledBiometricsByUserId(Long userId) {
        log.debug("Counting enabled biometrics by user ID: {}", userId);
        return loginPreferenceRepository.countByUser_IdAndBiometricEnabled(userId, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countUsersByAuthMethod(AuthenticationMethod authMethod) {
        log.debug("Counting users by authentication method: {}", authMethod);
        return loginPreferenceRepository.countByPrimaryMethodOrSecondaryMethod(authMethod, authMethod);
    }

    // Login method management operations
    @Override
    @Transactional
    public LoginPreference enableTwoFactor(Long preferenceId) {
        log.info("Enabling two-factor authentication for preference ID: {}", preferenceId);

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setTwoFactorEnabled(true);
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Two-factor authentication enabled successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public LoginPreference disableTwoFactor(Long preferenceId) {
        log.info("Disabling two-factor authentication for preference ID: {}", preferenceId);

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setTwoFactorEnabled(false);
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Two-factor authentication disabled successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public LoginPreference enableBiometric(Long preferenceId) {
        log.info("Enabling biometric authentication for preference ID: {}", preferenceId);

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setBiometricEnabled(true);
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Biometric authentication enabled successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public LoginPreference disableBiometric(Long preferenceId) {
        log.info("Disabling biometric authentication for preference ID: {}", preferenceId);

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setBiometricEnabled(false);
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Biometric authentication disabled successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public LoginPreference updateSessionTimeout(Long preferenceId, Integer timeoutMinutes) {
        log.info("Updating session timeout for preference ID: {} to: {} minutes", preferenceId, timeoutMinutes);

        if (timeoutMinutes == null || timeoutMinutes <= 0) {
            throw new IllegalArgumentException("Session timeout must be positive");
        }

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setSessionTimeoutMinutes(timeoutMinutes);
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Session timeout updated successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public LoginPreference lockAccount(Long preferenceId, Integer lockDurationMinutes) {
        log.info("Locking account for preference ID: {} for: {} minutes", preferenceId, lockDurationMinutes);

        if (lockDurationMinutes == null || lockDurationMinutes <= 0) {
            throw new IllegalArgumentException("Lock duration must be positive");
        }

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setAccountLockedUntil(LocalDateTime.now().plusMinutes(lockDurationMinutes));
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Account locked successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public LoginPreference unlockAccount(Long preferenceId) {
        log.info("Unlocking account for preference ID: {}", preferenceId);

        LoginPreference preference = loginPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Login preference not found: " + preferenceId));

        preference.setAccountLockedUntil(null);
        preference.setUpdatedAt(LocalDateTime.now());

        LoginPreference savedPreference = loginPreferenceRepository.save(preference);
        log.info("Account unlocked successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    // Maker-checker operations
    @Override
    @Transactional
    public String requestLoginPreferenceCreation(LoginPreference preference, Long requesterId) {
        log.info("Requesting login preference creation by requester: {}", requesterId);

        validateLoginPreference(preference);

        return makerCheckerService.createRequest(
                "LOGIN_PREFERENCE_CREATE",
                "LoginPreference",
                null,
                preference,
                requesterId,
                "Create login preference for method: " + preference.getPrimaryMethod());
    }

    @Override
    @Transactional
    public String requestLoginPreferenceUpdate(LoginPreference preference, Long requesterId) {
        log.info("Requesting login preference update by requester: {}", requesterId);

        validateLoginPreferenceForUpdate(preference);

        return makerCheckerService.createRequest(
                "LOGIN_PREFERENCE_UPDATE",
                "LoginPreference",
                preference.getId().toString(),
                preference,
                requesterId,
                "Update login preference: " + preference.getPrimaryMethod());
    }

    @Override
    @Transactional
    public String requestLoginPreferenceDeletion(Long preferenceId, Long requesterId) {
        log.info("Requesting login preference deletion by requester: {}", requesterId);

        Optional<LoginPreference> preference = loginPreferenceRepository.findById(preferenceId);
        if (preference.isEmpty()) {
            throw new IllegalArgumentException("Login preference not found: " + preferenceId);
        }

        return makerCheckerService.createRequest(
                "LOGIN_PREFERENCE_DELETE",
                "LoginPreference",
                preferenceId.toString(),
                null,
                requesterId,
                "Delete login preference: " + preference.get().getPrimaryMethod());
    }

    // Validation methods
    @Override
    public void validateLoginPreference(LoginPreference preference) {
        if (preference == null) {
            throw new IllegalArgumentException("Login preference cannot be null");
        }

        if (preference.getUser() == null) {
            throw new IllegalArgumentException("User is required");
        }

        if (preference.getPrimaryMethod() == null) {
            throw new IllegalArgumentException("Primary authentication method is required");
        }

        if (preference.getSessionTimeoutMinutes() != null && preference.getSessionTimeoutMinutes() <= 0) {
            throw new IllegalArgumentException("Session timeout must be positive");
        }
    }

    @Override
    public void validateLoginPreferenceForUpdate(LoginPreference preference) {
        validateLoginPreference(preference);

        if (preference.getId() == null) {
            throw new IllegalArgumentException("Login preference ID is required for update");
        }
    }
}