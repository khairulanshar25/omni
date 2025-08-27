package com.omnichannel.service;

import com.omnichannel.model.entity.LoginPreference;
import com.omnichannel.model.entity.LoginPreference.AuthenticationMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface LoginPreferenceService {

    // Basic CRUD operations
    LoginPreference createLoginPreference(LoginPreference preference);

    Optional<LoginPreference> getLoginPreferenceById(Long id);

    LoginPreference updateLoginPreference(LoginPreference preference);

    void deleteLoginPreference(Long id);

    Page<LoginPreference> getAllLoginPreferences(Pageable pageable);

    // Business logic methods
    List<LoginPreference> getLoginPreferencesByUserId(Long userId);

    List<LoginPreference> getLoginPreferencesByMethod(AuthenticationMethod authMethod);

    List<LoginPreference> getEnabledBiometricPreferencesByUserId(Long userId);

    Optional<LoginPreference> getLoginPreferenceByUserIdAndMethod(Long userId, AuthenticationMethod authMethod);

    Long countEnabledBiometricsByUserId(Long userId);

    Long countUsersByAuthMethod(AuthenticationMethod authMethod);

    // Login method management operations
    LoginPreference enableTwoFactor(Long preferenceId);

    LoginPreference disableTwoFactor(Long preferenceId);

    LoginPreference enableBiometric(Long preferenceId);

    LoginPreference disableBiometric(Long preferenceId);

    LoginPreference updateSessionTimeout(Long preferenceId, Integer timeoutMinutes);

    LoginPreference lockAccount(Long preferenceId, Integer lockDurationMinutes);

    LoginPreference unlockAccount(Long preferenceId);

    // Maker-checker operations
    String requestLoginPreferenceCreation(LoginPreference preference, Long requesterId);

    String requestLoginPreferenceUpdate(LoginPreference preference, Long requesterId);

    String requestLoginPreferenceDeletion(Long preferenceId, Long requesterId);

    // Validation methods
    void validateLoginPreference(LoginPreference preference);

    void validateLoginPreferenceForUpdate(LoginPreference preference);
}