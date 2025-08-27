package com.omnichannel.service.impl;

import com.omnichannel.model.entity.DigitalTokenPreference;
import com.omnichannel.model.entity.DigitalTokenPreference.TokenType;
import com.omnichannel.repository.DigitalTokenPreferenceRepository;
import com.omnichannel.repository.UserRepository;
import com.omnichannel.service.DigitalTokenPreferenceService;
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
public class DigitalTokenPreferenceServiceImpl implements DigitalTokenPreferenceService {

    private static final Logger log = LoggerFactory.getLogger(DigitalTokenPreferenceServiceImpl.class);

    private DigitalTokenPreferenceRepository digitalTokenPreferenceRepository;
    private MakerCheckerService makerCheckerService;

    @Override
    @Transactional
    public DigitalTokenPreference createDigitalTokenPreference(DigitalTokenPreference preference) {
        log.info("Creating digital token preference for user ID: {}", preference.getUser().getId());

        validateDigitalTokenPreference(preference);

        preference.setCreatedAt(LocalDateTime.now());
        preference.setUpdatedAt(LocalDateTime.now());

        if (preference.getEnabled() == null) {
            preference.setEnabled(true);
        }

        DigitalTokenPreference savedPreference = digitalTokenPreferenceRepository.save(preference);
        log.info("Digital token preference created successfully with ID: {}", savedPreference.getId());

        return savedPreference;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DigitalTokenPreference> getDigitalTokenPreferenceById(Long id) {
        log.debug("Fetching digital token preference by ID: {}", id);
        return digitalTokenPreferenceRepository.findById(id);
    }

    @Override
    @Transactional
    public DigitalTokenPreference updateDigitalTokenPreference(DigitalTokenPreference preference) {
        log.info("Updating digital token preference: {}", preference.getId());

        validateDigitalTokenPreferenceForUpdate(preference);

        Optional<DigitalTokenPreference> existingPreference = digitalTokenPreferenceRepository
                .findById(preference.getId());
        if (existingPreference.isEmpty()) {
            throw new IllegalArgumentException("Digital token preference not found with ID: " + preference.getId());
        }

        preference.setUpdatedAt(LocalDateTime.now());

        DigitalTokenPreference savedPreference = digitalTokenPreferenceRepository.save(preference);
        log.info("Digital token preference updated successfully: {}", savedPreference.getId());

        return savedPreference;
    }

    @Override
    @Transactional
    public void deleteDigitalTokenPreference(Long id) {
        log.info("Deleting digital token preference with ID: {}", id);

        Optional<DigitalTokenPreference> preference = digitalTokenPreferenceRepository.findById(id);
        if (preference.isEmpty()) {
            throw new IllegalArgumentException("Digital token preference not found with ID: " + id);
        }

        digitalTokenPreferenceRepository.deleteById(id);
        log.info("Digital token preference deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DigitalTokenPreference> getAllDigitalTokenPreferences(Pageable pageable) {
        log.debug("Fetching all digital token preferences with pagination");
        return digitalTokenPreferenceRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DigitalTokenPreference> getDigitalTokenPreferencesByUserId(Long userId) {
        log.debug("Fetching digital token preferences by user ID: {}", userId);
        return digitalTokenPreferenceRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DigitalTokenPreference> getDigitalTokenPreferencesByTokenType(TokenType tokenType) {
        log.debug("Fetching digital token preferences by token type: {}", tokenType);
        return digitalTokenPreferenceRepository.findByTokenType(tokenType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DigitalTokenPreference> getEnabledDigitalTokenPreferencesByUserId(Long userId) {
        log.debug("Fetching enabled digital token preferences by user ID: {}", userId);
        return digitalTokenPreferenceRepository.findByUserIdAndEnabled(userId, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DigitalTokenPreference> getDigitalTokenPreferenceByUserIdAndType(Long userId, TokenType tokenType) {
        log.debug("Fetching digital token preference by user ID: {} and token type: {}", userId, tokenType);
        return digitalTokenPreferenceRepository.findByUserIdAndTokenType(userId, tokenType);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countEnabledTokensByUserId(Long userId) {
        log.debug("Counting enabled tokens by user ID: {}", userId);
        return digitalTokenPreferenceRepository.countByUserIdAndEnabled(userId, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countTokensByType(TokenType tokenType) {
        log.debug("Counting tokens by type: {}", tokenType);
        return digitalTokenPreferenceRepository.countByTokenType(tokenType);
    }

    // Token management operations
    @Override
    @Transactional
    public DigitalTokenPreference enableToken(Long preferenceId) {
        log.info("Enabling token for preference ID: {}", preferenceId);

        DigitalTokenPreference preference = digitalTokenPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Digital token preference not found: " + preferenceId));

        preference.setEnabled(true);
        preference.setUpdatedAt(LocalDateTime.now());

        DigitalTokenPreference savedPreference = digitalTokenPreferenceRepository.save(preference);
        log.info("Token enabled successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public DigitalTokenPreference disableToken(Long preferenceId) {
        log.info("Disabling token for preference ID: {}", preferenceId);

        DigitalTokenPreference preference = digitalTokenPreferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Digital token preference not found: " + preferenceId));

        preference.setEnabled(false);
        preference.setUpdatedAt(LocalDateTime.now());

        DigitalTokenPreference savedPreference = digitalTokenPreferenceRepository.save(preference);
        log.info("Token disabled successfully for preference: {}", preferenceId);

        return savedPreference;
    }

    @Override
    @Transactional
    public void enableAllTokensForUser(Long userId) {
        log.info("Enabling all tokens for user ID: {}", userId);

        List<DigitalTokenPreference> preferences = digitalTokenPreferenceRepository.findByUserId(userId);
        for (DigitalTokenPreference preference : preferences) {
            preference.setEnabled(true);
            preference.setUpdatedAt(LocalDateTime.now());
        }

        digitalTokenPreferenceRepository.saveAll(preferences);
        log.info("All tokens enabled for user: {}", userId);
    }

    @Override
    @Transactional
    public void disableAllTokensForUser(Long userId) {
        log.info("Disabling all tokens for user ID: {}", userId);

        List<DigitalTokenPreference> preferences = digitalTokenPreferenceRepository.findByUserId(userId);
        for (DigitalTokenPreference preference : preferences) {
            preference.setEnabled(false);
            preference.setUpdatedAt(LocalDateTime.now());
        }

        digitalTokenPreferenceRepository.saveAll(preferences);
        log.info("All tokens disabled for user: {}", userId);
    }

    // Maker-checker operations
    @Override
    @Transactional
    public String requestDigitalTokenPreferenceCreation(DigitalTokenPreference preference, Long requesterId) {
        log.info("Requesting digital token preference creation by requester: {}", requesterId);

        validateDigitalTokenPreference(preference);

        return makerCheckerService.createRequest(
                "DIGITAL_TOKEN_PREFERENCE_CREATE",
                "DigitalTokenPreference",
                null,
                preference,
                requesterId,
                "Create digital token preference for type: " + preference.getTokenType());
    }

    @Override
    @Transactional
    public String requestDigitalTokenPreferenceUpdate(DigitalTokenPreference preference, Long requesterId) {
        log.info("Requesting digital token preference update by requester: {}", requesterId);

        validateDigitalTokenPreferenceForUpdate(preference);

        return makerCheckerService.createRequest(
                "DIGITAL_TOKEN_PREFERENCE_UPDATE",
                "DigitalTokenPreference",
                preference.getId().toString(),
                preference,
                requesterId,
                "Update digital token preference: " + preference.getTokenType());
    }

    @Override
    @Transactional
    public String requestDigitalTokenPreferenceDeletion(Long preferenceId, Long requesterId) {
        log.info("Requesting digital token preference deletion by requester: {}", requesterId);

        Optional<DigitalTokenPreference> preference = digitalTokenPreferenceRepository.findById(preferenceId);
        if (preference.isEmpty()) {
            throw new IllegalArgumentException("Digital token preference not found: " + preferenceId);
        }

        return makerCheckerService.createRequest(
                "DIGITAL_TOKEN_PREFERENCE_DELETE",
                "DigitalTokenPreference",
                preferenceId.toString(),
                null,
                requesterId,
                "Delete digital token preference: " + preference.get().getTokenType());
    }

    // Validation methods
    @Override
    public void validateDigitalTokenPreference(DigitalTokenPreference preference) {
        if (preference == null) {
            throw new IllegalArgumentException("Digital token preference cannot be null");
        }

        if (preference.getUser() == null) {
            throw new IllegalArgumentException("User is required");
        }

        if (preference.getTokenType() == null) {
            throw new IllegalArgumentException("Token type is required");
        }
    }

    @Override
    public void validateDigitalTokenPreferenceForUpdate(DigitalTokenPreference preference) {
        validateDigitalTokenPreference(preference);

        if (preference.getId() == null) {
            throw new IllegalArgumentException("Digital token preference ID is required for update");
        }
    }
}