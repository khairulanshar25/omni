package com.omnichannel.service;

import com.omnichannel.model.entity.NotificationPreference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface NotificationPreferenceService {

    // Basic CRUD operations
    NotificationPreference createNotificationPreference(NotificationPreference preference);

    Optional<NotificationPreference> getNotificationPreferenceById(Long id);

    NotificationPreference updateNotificationPreference(NotificationPreference preference);

    void deleteNotificationPreference(Long id);

    Page<NotificationPreference> getAllNotificationPreferences(Pageable pageable);

    // Business logic methods
    List<NotificationPreference> getNotificationPreferencesByUserId(Long userId);

    Optional<NotificationPreference> getNotificationPreferenceByUserIdAndType(Long userId, String notificationType);

    List<NotificationPreference> getEnabledNotificationPreferencesByUserId(Long userId);

    List<NotificationPreference> getNotificationPreferencesByType(String notificationType);

    Long countEnabledNotificationsByUserId(Long userId);

    // Preference management operations
    NotificationPreference enableNotification(Long preferenceId);

    NotificationPreference disableNotification(Long preferenceId);

    NotificationPreference updateNotificationChannel(Long preferenceId, String newChannel);

    void enableAllNotificationsForUser(Long userId);

    void disableAllNotificationsForUser(Long userId);

    // Maker-checker operations
    String requestNotificationPreferenceCreation(NotificationPreference preference, Long requesterId);

    String requestNotificationPreferenceUpdate(NotificationPreference preference, Long requesterId);

    String requestNotificationPreferenceDeletion(Long preferenceId, Long requesterId);

    // Validation methods
    void validateNotificationPreference(NotificationPreference preference);

    void validateNotificationPreferenceForUpdate(NotificationPreference preference);
}