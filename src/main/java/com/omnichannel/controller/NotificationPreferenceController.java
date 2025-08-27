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

import com.omnichannel.model.entity.NotificationPreference;
import com.omnichannel.service.NotificationPreferenceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/notification-preferences")
public class NotificationPreferenceController {

    private final NotificationPreferenceService notificationPreferenceService;

    public NotificationPreferenceController(NotificationPreferenceService notificationPreferenceService) {
        this.notificationPreferenceService = notificationPreferenceService;
    }

    // Basic CRUD operations
    @PostMapping
    public ResponseEntity<NotificationPreference> createNotificationPreference(
            @Valid @RequestBody NotificationPreference preference) {
        try {
            NotificationPreference createdPreference = notificationPreferenceService
                    .createNotificationPreference(preference);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPreference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationPreference> getNotificationPreferenceById(@PathVariable Long id) {
        Optional<NotificationPreference> preference = notificationPreferenceService.getNotificationPreferenceById(id);
        return preference.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationPreference> updateNotificationPreference(@PathVariable Long id,
            @Valid @RequestBody NotificationPreference preference) {
        try {
            preference.setId(id);
            NotificationPreference updatedPreference = notificationPreferenceService
                    .updateNotificationPreference(preference);
            return ResponseEntity.ok(updatedPreference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotificationPreference(@PathVariable Long id) {
        try {
            notificationPreferenceService.deleteNotificationPreference(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<NotificationPreference>> getAllNotificationPreferences(Pageable pageable) {
        Page<NotificationPreference> preferences = notificationPreferenceService
                .getAllNotificationPreferences(pageable);
        return ResponseEntity.ok(preferences);
    }

    // Business logic methods
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationPreference>> getNotificationPreferencesByUserId(@PathVariable Long userId) {
        List<NotificationPreference> preferences = notificationPreferenceService
                .getNotificationPreferencesByUserId(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/user/{userId}/type/{notificationType}")
    public ResponseEntity<NotificationPreference> getNotificationPreferenceByUserIdAndType(@PathVariable Long userId,
            @PathVariable String notificationType) {
        Optional<NotificationPreference> preference = notificationPreferenceService
                .getNotificationPreferenceByUserIdAndType(userId, notificationType);
        return preference.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}/enabled")
    public ResponseEntity<List<NotificationPreference>> getEnabledNotificationPreferencesByUserId(
            @PathVariable Long userId) {
        List<NotificationPreference> preferences = notificationPreferenceService
                .getEnabledNotificationPreferencesByUserId(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/type/{notificationType}")
    public ResponseEntity<List<NotificationPreference>> getNotificationPreferencesByType(
            @PathVariable String notificationType) {
        List<NotificationPreference> preferences = notificationPreferenceService
                .getNotificationPreferencesByType(notificationType);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/user/{userId}/count/enabled")
    public ResponseEntity<Long> countEnabledNotificationsByUserId(@PathVariable Long userId) {
        Long count = notificationPreferenceService.countEnabledNotificationsByUserId(userId);
        return ResponseEntity.ok(count);
    }

    // Preference management operations
    @PutMapping("/{id}/enable")
    public ResponseEntity<NotificationPreference> enableNotification(@PathVariable Long id) {
        try {
            NotificationPreference preference = notificationPreferenceService.enableNotification(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<NotificationPreference> disableNotification(@PathVariable Long id) {
        try {
            NotificationPreference preference = notificationPreferenceService.disableNotification(id);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/channel/{newChannel}")
    public ResponseEntity<NotificationPreference> updateNotificationChannel(@PathVariable Long id,
            @PathVariable String newChannel) {
        try {
            NotificationPreference preference = notificationPreferenceService.updateNotificationChannel(id, newChannel);
            return ResponseEntity.ok(preference);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/user/{userId}/enable-all")
    public ResponseEntity<Void> enableAllNotificationsForUser(@PathVariable Long userId) {
        try {
            notificationPreferenceService.enableAllNotificationsForUser(userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/user/{userId}/disable-all")
    public ResponseEntity<Void> disableAllNotificationsForUser(@PathVariable Long userId) {
        try {
            notificationPreferenceService.disableAllNotificationsForUser(userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Maker-checker operations
    @PostMapping("/requests")
    public ResponseEntity<String> requestNotificationPreferenceCreation(
            @Valid @RequestBody NotificationPreference preference, @RequestParam Long requesterId) {
        try {
            String requestId = notificationPreferenceService.requestNotificationPreferenceCreation(preference,
                    requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/requests")
    public ResponseEntity<String> requestNotificationPreferenceUpdate(@PathVariable Long id,
            @Valid @RequestBody NotificationPreference preference, @RequestParam Long requesterId) {
        try {
            preference.setId(id);
            String requestId = notificationPreferenceService.requestNotificationPreferenceUpdate(preference,
                    requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}/requests")
    public ResponseEntity<String> requestNotificationPreferenceDeletion(@PathVariable Long id,
            @RequestParam Long requesterId) {
        try {
            String requestId = notificationPreferenceService.requestNotificationPreferenceDeletion(id, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}