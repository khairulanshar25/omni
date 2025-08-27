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

import com.omnichannel.model.entity.LoginPreference;
import com.omnichannel.model.entity.LoginPreference.AuthenticationMethod;
import com.omnichannel.service.LoginPreferenceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/login-preferences")
public class LoginPreferenceController {

    private final LoginPreferenceService loginPreferenceService;

    public LoginPreferenceController(LoginPreferenceService loginPreferenceService) {
        this.loginPreferenceService = loginPreferenceService;
    }

    // Basic CRUD operations
    @PostMapping
    public ResponseEntity<LoginPreference> createLoginPreference(@Valid @RequestBody LoginPreference preference) {
        try {
            LoginPreference createdPreference = loginPreferenceService.createLoginPreference(preference);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPreference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoginPreference> getLoginPreferenceById(@PathVariable Long id) {
        Optional<LoginPreference> preference = loginPreferenceService.getLoginPreferenceById(id);
        return preference.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<LoginPreference> updateLoginPreference(@PathVariable Long id,
            @Valid @RequestBody LoginPreference preference) {
        try {
            preference.setId(id);
            LoginPreference updatedPreference = loginPreferenceService.updateLoginPreference(preference);
            return ResponseEntity.ok(updatedPreference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLoginPreference(@PathVariable Long id) {
        try {
            loginPreferenceService.deleteLoginPreference(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<LoginPreference>> getAllLoginPreferences(Pageable pageable) {
        Page<LoginPreference> preferences = loginPreferenceService.getAllLoginPreferences(pageable);
        return ResponseEntity.ok(preferences);
    }

    // Business logic methods
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoginPreference>> getLoginPreferencesByUserId(@PathVariable Long userId) {
        List<LoginPreference> preferences = loginPreferenceService.getLoginPreferencesByUserId(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/method/{authMethod}")
    public ResponseEntity<List<LoginPreference>> getLoginPreferencesByMethod(
            @PathVariable AuthenticationMethod authMethod) {
        List<LoginPreference> preferences = loginPreferenceService.getLoginPreferencesByMethod(authMethod);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/user/{userId}/biometric/enabled")
    public ResponseEntity<List<LoginPreference>> getEnabledBiometricPreferencesByUserId(@PathVariable Long userId) {
        List<LoginPreference> preferences = loginPreferenceService.getEnabledBiometricPreferencesByUserId(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/user/{userId}/method/{authMethod}")
    public ResponseEntity<LoginPreference> getLoginPreferenceByUserIdAndMethod(@PathVariable Long userId,
            @PathVariable AuthenticationMethod authMethod) {
        Optional<LoginPreference> preference = loginPreferenceService.getLoginPreferenceByUserIdAndMethod(userId,
                authMethod);
        return preference.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}/count/biometric/enabled")
    public ResponseEntity<Long> countEnabledBiometricsByUserId(@PathVariable Long userId) {
        Long count = loginPreferenceService.countEnabledBiometricsByUserId(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/method/{authMethod}")
    public ResponseEntity<Long> countUsersByAuthMethod(@PathVariable AuthenticationMethod authMethod) {
        Long count = loginPreferenceService.countUsersByAuthMethod(authMethod);
        return ResponseEntity.ok(count);
    }

    // Login method management operations
    @PutMapping("/{id}/two-factor/enable")
    public ResponseEntity<LoginPreference> enableTwoFactor(@PathVariable Long id) {
        try {
            LoginPreference preference = loginPreferenceService.enableTwoFactor(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/two-factor/disable")
    public ResponseEntity<LoginPreference> disableTwoFactor(@PathVariable Long id) {
        try {
            LoginPreference preference = loginPreferenceService.disableTwoFactor(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/biometric/enable")
    public ResponseEntity<LoginPreference> enableBiometric(@PathVariable Long id) {
        try {
            LoginPreference preference = loginPreferenceService.enableBiometric(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/biometric/disable")
    public ResponseEntity<LoginPreference> disableBiometric(@PathVariable Long id) {
        try {
            LoginPreference preference = loginPreferenceService.disableBiometric(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/session-timeout")
    public ResponseEntity<LoginPreference> updateSessionTimeout(@PathVariable Long id,
            @RequestParam Integer timeoutMinutes) {
        try {
            LoginPreference preference = loginPreferenceService.updateSessionTimeout(id, timeoutMinutes);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/lock")
    public ResponseEntity<LoginPreference> lockAccount(@PathVariable Long id,
            @RequestParam Integer lockDurationMinutes) {
        try {
            LoginPreference preference = loginPreferenceService.lockAccount(id, lockDurationMinutes);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/unlock")
    public ResponseEntity<LoginPreference> unlockAccount(@PathVariable Long id) {
        try {
            LoginPreference preference = loginPreferenceService.unlockAccount(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Maker-checker operations
    @PostMapping("/requests")
    public ResponseEntity<String> requestLoginPreferenceCreation(@Valid @RequestBody LoginPreference preference,
            @RequestParam Long requesterId) {
        try {
            String requestId = loginPreferenceService.requestLoginPreferenceCreation(preference, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/requests")
    public ResponseEntity<String> requestLoginPreferenceUpdate(@PathVariable Long id,
            @Valid @RequestBody LoginPreference preference, @RequestParam Long requesterId) {
        try {
            preference.setId(id);
            String requestId = loginPreferenceService.requestLoginPreferenceUpdate(preference, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}/requests")
    public ResponseEntity<String> requestLoginPreferenceDeletion(@PathVariable Long id,
            @RequestParam Long requesterId) {
        try {
            String requestId = loginPreferenceService.requestLoginPreferenceDeletion(id, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}