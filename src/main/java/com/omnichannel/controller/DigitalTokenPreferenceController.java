package com.omnichannel.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.omnichannel.model.entity.DigitalTokenPreference;
import com.omnichannel.model.entity.DigitalTokenPreference.TokenType;
import com.omnichannel.service.DigitalTokenPreferenceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/digital-token-preferences")
public class DigitalTokenPreferenceController {

    private final DigitalTokenPreferenceService digitalTokenPreferenceService;

    public DigitalTokenPreferenceController(DigitalTokenPreferenceService digitalTokenPreferenceService) {
        this.digitalTokenPreferenceService = digitalTokenPreferenceService;
    }

    // Basic CRUD operations
    @PostMapping
    public ResponseEntity<DigitalTokenPreference> createDigitalTokenPreference(
            @Valid @RequestBody DigitalTokenPreference preference) {
        try {
            DigitalTokenPreference createdPreference = digitalTokenPreferenceService
                    .createDigitalTokenPreference(preference);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPreference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<DigitalTokenPreference> getDigitalTokenPreferenceById(@PathVariable Long id) {
        Optional<DigitalTokenPreference> preference = digitalTokenPreferenceService.getDigitalTokenPreferenceById(id);
        return preference.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DigitalTokenPreference> updateDigitalTokenPreference(@PathVariable Long id,
            @Valid @RequestBody DigitalTokenPreference preference) {
        try {
            preference.setId(id);
            DigitalTokenPreference updatedPreference = digitalTokenPreferenceService
                    .updateDigitalTokenPreference(preference);
            return ResponseEntity.ok(updatedPreference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDigitalTokenPreference(@PathVariable Long id) {
        try {
            digitalTokenPreferenceService.deleteDigitalTokenPreference(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<DigitalTokenPreference>> getAllDigitalTokenPreferences(Pageable pageable) {
        Page<DigitalTokenPreference> preferences = digitalTokenPreferenceService
                .getAllDigitalTokenPreferences(pageable);
        return ResponseEntity.ok(preferences);
    }

    // Business logic methods
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DigitalTokenPreference>> getDigitalTokenPreferencesByUserId(@PathVariable Long userId) {
        List<DigitalTokenPreference> preferences = digitalTokenPreferenceService
                .getDigitalTokenPreferencesByUserId(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/token-type/{tokenType}")
    public ResponseEntity<List<DigitalTokenPreference>> getDigitalTokenPreferencesByTokenType(
            @PathVariable TokenType tokenType) {
        List<DigitalTokenPreference> preferences = digitalTokenPreferenceService
                .getDigitalTokenPreferencesByTokenType(tokenType);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/user/{userId}/enabled")
    public ResponseEntity<List<DigitalTokenPreference>> getEnabledDigitalTokenPreferencesByUserId(
            @PathVariable Long userId) {
        List<DigitalTokenPreference> preferences = digitalTokenPreferenceService
                .getEnabledDigitalTokenPreferencesByUserId(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/user/{userId}/token-type/{tokenType}")
    public ResponseEntity<DigitalTokenPreference> getDigitalTokenPreferenceByUserIdAndType(@PathVariable Long userId,
            @PathVariable TokenType tokenType) {
        Optional<DigitalTokenPreference> preference = digitalTokenPreferenceService
                .getDigitalTokenPreferenceByUserIdAndType(userId, tokenType);
        return preference.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}/count/enabled")
    public ResponseEntity<Long> countEnabledTokensByUserId(@PathVariable Long userId) {
        Long count = digitalTokenPreferenceService.countEnabledTokensByUserId(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/token-type/{tokenType}")
    public ResponseEntity<Long> countTokensByType(@PathVariable TokenType tokenType) {
        Long count = digitalTokenPreferenceService.countTokensByType(tokenType);
        return ResponseEntity.ok(count);
    }

    // Token management operations
    @PutMapping("/{id}/enable")
    public ResponseEntity<DigitalTokenPreference> enableToken(@PathVariable Long id) {
        try {
            DigitalTokenPreference preference = digitalTokenPreferenceService.enableToken(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<DigitalTokenPreference> disableToken(@PathVariable Long id) {
        try {
            DigitalTokenPreference preference = digitalTokenPreferenceService.disableToken(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/user/{userId}/enable-all")
    public ResponseEntity<Void> enableAllTokensForUser(@PathVariable Long userId) {
        try {
            digitalTokenPreferenceService.enableAllTokensForUser(userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/user/{userId}/disable-all")
    public ResponseEntity<Void> disableAllTokensForUser(@PathVariable Long userId) {
        try {
            digitalTokenPreferenceService.disableAllTokensForUser(userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Maker-checker operations
    @PostMapping("/requests")
    public ResponseEntity<String> requestDigitalTokenPreferenceCreation(
            @Valid @RequestBody DigitalTokenPreference preference, @RequestParam Long requesterId) {
        try {
            String requestId = digitalTokenPreferenceService.requestDigitalTokenPreferenceCreation(preference,
                    requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/requests")
    public ResponseEntity<String> requestDigitalTokenPreferenceUpdate(@PathVariable Long id,
            @Valid @RequestBody DigitalTokenPreference preference, @RequestParam Long requesterId) {
        try {
            preference.setId(id);
            String requestId = digitalTokenPreferenceService.requestDigitalTokenPreferenceUpdate(preference,
                    requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}/requests")
    public ResponseEntity<String> requestDigitalTokenPreferenceDeletion(@PathVariable Long id,
            @RequestParam Long requesterId) {
        try {
            String requestId = digitalTokenPreferenceService.requestDigitalTokenPreferenceDeletion(id, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}