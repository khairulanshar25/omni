package com.omnichannel.repository;

import com.omnichannel.model.entity.NotificationPreference;
import com.omnichannel.model.entity.NotificationPreference.NotificationType;
import com.omnichannel.model.entity.NotificationPreference.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {

    List<NotificationPreference> findByUserId(Long userId);

    List<NotificationPreference> findByUserIdAndEnabled(Long userId, Boolean enabled);

    List<NotificationPreference> findByType(NotificationType type);

    List<NotificationPreference> findByChannel(NotificationChannel channel);

    Optional<NotificationPreference> findByUserIdAndType(Long userId, NotificationType type);

    List<NotificationPreference> findByUserIdAndTypeIn(Long userId, List<NotificationType> types);

    @Query("SELECT np FROM NotificationPreference np WHERE np.user.id = :userId AND np.enabled = true")
    List<NotificationPreference> findEnabledNotificationsByUserId(@Param("userId") Long userId);

    @Query("SELECT np FROM NotificationPreference np WHERE np.type = :type AND np.enabled = true")
    List<NotificationPreference> findEnabledNotificationsByType(@Param("type") NotificationType type);

    @Query("SELECT COUNT(np) FROM NotificationPreference np WHERE np.user.id = :userId AND np.enabled = true")
    Long countEnabledNotificationsByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT np.type FROM NotificationPreference np WHERE np.user.id = :userId AND np.enabled = true")
    List<NotificationType> findEnabledNotificationTypesByUserId(@Param("userId") Long userId);

    @Query("SELECT np FROM NotificationPreference np WHERE np.user.id = :userId AND np.securityAlerts = true")
    List<NotificationPreference> findSecurityEnabledByUserId(@Param("userId") Long userId);

    @Query("SELECT np FROM NotificationPreference np WHERE np.user.id = :userId AND np.transactionAlerts = true")
    List<NotificationPreference> findTransactionEnabledByUserId(@Param("userId") Long userId);
}