package com.omnichannel.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.omnichannel.model.entity.NotificationPreference;
import com.omnichannel.model.entity.NotificationPreference.NotificationType;
import com.omnichannel.repository.NotificationPreferenceRepository;
import com.omnichannel.service.MakerCheckerService;
import com.omnichannel.service.NotificationPreferenceService;

public class NotificationPreferenceServiceImpl implements NotificationPreferenceService {

    private final NotificationPreferenceRepository notificationPreferenceRepository;
    private final MakerCheckerService makerCheckerService;

    public NotificationPreferenceServiceImpl(NotificationPreferenceRepository notificationPreferenceRepository,
            MakerCheckerService makerCheckerService) {
        this.notificationPreferenceRepository = notificationPreferenceRepository;
        this.makerCheckerService = makerCheckerService;
    }

    @Override
    public NotificationPreference createNotificationPreference(NotificationPreference preference) {
        validateNotificationPreference(preference);
        return notificationPreferenceRepository.save(preference);
    }

    @Override
    public Optional<NotificationPreference> getNotificationPreferenceById(Long id) {
        return notificationPreferenceRepository.findById(id);
    }

    @Override
    public NotificationPreference updateNotificationPreference(NotificationPreference preference) {
        validateNotificationPreferenceForUpdate(preference);
        return notificationPreferenceRepository.save(preference);
    }

    @Override
    public void deleteNotificationPreference(Long id) {
        notificationPreferenceRepository.deleteById(id);
    }

    @Override
    public Page<NotificationPreference> getAllNotificationPreferences(Pageable pageable) {
        return notificationPreferenceRepository.findAll(pageable);
    }

    @Override
    public List<NotificationPreference> getNotificationPreferencesByUserId(Long userId) {
        return notificationPreferenceRepository.findByUserId(userId);
    }

    @Override
    public Optional<NotificationPreference> getNotificationPreferenceByUserIdAndType(Long userId,
            String notificationType) {
        NotificationType type = NotificationType.valueOf(notificationType.toUpperCase());
        return notificationPreferenceRepository.findByUserIdAndType(userId, type);
    }

    @Override
    public List<NotificationPreference> getEnabledNotificationPreferencesByUserId(Long userId) {
        return notificationPreferenceRepository.findEnabledNotificationsByUserId(userId);
    }

    @Override
    public List<NotificationPreference> getNotificationPreferencesByType(String notificationType) {
        NotificationType type = NotificationType.valueOf(notificationType.toUpperCase());
        return notificationPreferenceRepository.findByType(type);
    }

    @Override
    public Long countEnabledNotificationsByUserId(Long userId) {
        return notificationPreferenceRepository.countEnabledNotificationsByUserId(userId);
    }

    @Override
    public NotificationPreference enableNotification(Long preferenceId) {
        Optional<NotificationPreference> optionalPreference = notificationPreferenceRepository.findById(preferenceId);
        if (optionalPreference.isEmpty()) {
            throw new IllegalArgumentException("Notification preference not found with ID: " + preferenceId);
        }

        NotificationPreference preference = optionalPreference.get();
        preference.setEnabled(true);
        return notificationPreferenceRepository.save(preference);
    }

    @Override
    public NotificationPreference disableNotification(Long preferenceId) {
        Optional<NotificationPreference> optionalPreference = notificationPreferenceRepository.findById(preferenceId);
        if (optionalPreference.isEmpty()) {
            throw new IllegalArgumentException("Notification preference not found with ID: " + preferenceId);
        }

        NotificationPreference preference = optionalPreference.get();
        preference.setEnabled(false);
        return notificationPreferenceRepository.save(preference);
    }

    @Override
    public NotificationPreference updateNotificationChannel(Long preferenceId, String newChannel) {
        Optional<NotificationPreference> optionalPreference = notificationPreferenceRepository.findById(preferenceId);
        if (optionalPreference.isEmpty()) {
            throw new IllegalArgumentException("Notification preference not found with ID: " + preferenceId);
        }

        NotificationPreference preference = optionalPreference.get();
        NotificationPreference.NotificationChannel channel = NotificationPreference.NotificationChannel
                .valueOf(newChannel.toUpperCase());
        preference.setChannel(channel);
        return notificationPreferenceRepository.save(preference);
    }

    @Override
    public void enableAllNotificationsForUser(Long userId) {
        List<NotificationPreference> preferences = notificationPreferenceRepository.findByUserId(userId);
        for (NotificationPreference preference : preferences) {
            preference.setEnabled(true);
        }
        notificationPreferenceRepository.saveAll(preferences);
    }

    @Override
    public void disableAllNotificationsForUser(Long userId) {
        List<NotificationPreference> preferences = notificationPreferenceRepository.findByUserId(userId);
        for (NotificationPreference preference : preferences) {
            preference.setEnabled(false);
        }
        notificationPreferenceRepository.saveAll(preferences);
    }

    @Override
    public String requestNotificationPreferenceCreation(NotificationPreference preference, Long requesterId) {
        return makerCheckerService.createRequest(
                "CREATE",
                "NOTIFICATION_PREFERENCE",
                null,
                preference,
                requesterId,
                "Create notification preference for user: " + preference.getUser().getId());
    }

    @Override
    public String requestNotificationPreferenceUpdate(NotificationPreference preference, Long requesterId) {
        return makerCheckerService.createRequest(
                "UPDATE",
                "NOTIFICATION_PREFERENCE",
                preference.getId().toString(),
                preference,
                requesterId,
                "Update notification preference with ID: " + preference.getId());
    }

    @Override
    public String requestNotificationPreferenceDeletion(Long preferenceId, Long requesterId) {
        return makerCheckerService.createRequest(
                "DELETE",
                "NOTIFICATION_PREFERENCE",
                preferenceId.toString(),
                null,
                requesterId,
                "Delete notification preference with ID: " + preferenceId);
    }

    @Override
    public void validateNotificationPreference(NotificationPreference preference) {
        if (preference == null) {
            throw new IllegalArgumentException("Notification preference cannot be null");
        }
        if (preference.getUser() == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (preference.getType() == null) {
            throw new IllegalArgumentException("Notification type cannot be null");
        }
        if (preference.getChannel() == null) {
            throw new IllegalArgumentException("Notification channel cannot be null");
        }
    }

    @Override
    public void validateNotificationPreferenceForUpdate(NotificationPreference preference) {
        validateNotificationPreference(preference);
        if (preference.getId() == null) {
            throw new IllegalArgumentException("Notification preference ID cannot be null for update");
        }
        if (!notificationPreferenceRepository.existsById(preference.getId())) {
            throw new IllegalArgumentException("Notification preference not found with ID: " + preference.getId());
        }
    }
}