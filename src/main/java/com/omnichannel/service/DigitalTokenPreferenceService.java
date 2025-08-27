package com.omnichannel.service;

import com.omnichannel.model.entity.DigitalTokenPreference;
import com.omnichannel.model.entity.DigitalTokenPreference.TokenType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface DigitalTokenPreferenceService {

    // Basic CRUD operations
    DigitalTokenPreference createDigitalTokenPreference(DigitalTokenPreference preference);

    Optional<DigitalTokenPreference> getDigitalTokenPreferenceById(Long id);

    DigitalTokenPreference updateDigitalTokenPreference(DigitalTokenPreference preference);

    void deleteDigitalTokenPreference(Long id);

    Page<DigitalTokenPreference> getAllDigitalTokenPreferences(Pageable pageable);

    // Business logic methods
    List<DigitalTokenPreference> getDigitalTokenPreferencesByUserId(Long userId);

    List<DigitalTokenPreference> getDigitalTokenPreferencesByTokenType(TokenType tokenType);

    List<DigitalTokenPreference> getEnabledDigitalTokenPreferencesByUserId(Long userId);

    Optional<DigitalTokenPreference> getDigitalTokenPreferenceByUserIdAndType(Long userId, TokenType tokenType);

    Long countEnabledTokensByUserId(Long userId);

    Long countTokensByType(TokenType tokenType);

    // Token management operations
    DigitalTokenPreference enableToken(Long preferenceId);

    DigitalTokenPreference disableToken(Long preferenceId);

    void enableAllTokensForUser(Long userId);

    void disableAllTokensForUser(Long userId);

    // Maker-checker operations
    String requestDigitalTokenPreferenceCreation(DigitalTokenPreference preference, Long requesterId);

    String requestDigitalTokenPreferenceUpdate(DigitalTokenPreference preference, Long requesterId);

    String requestDigitalTokenPreferenceDeletion(Long preferenceId, Long requesterId);

    // Validation methods
    void validateDigitalTokenPreference(DigitalTokenPreference preference);

    void validateDigitalTokenPreferenceForUpdate(DigitalTokenPreference preference);
}