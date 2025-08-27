package com.omnichannel.repository;

import com.omnichannel.model.entity.LoginPreference;
import com.omnichannel.model.entity.LoginPreference.AuthenticationMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoginPreferenceRepository extends JpaRepository<LoginPreference, Long> {

    Optional<LoginPreference> findByUser_Id(Long userId);

    List<LoginPreference> findByPrimaryMethod(AuthenticationMethod primaryMethod);

    List<LoginPreference> findBySecondaryMethod(AuthenticationMethod secondaryMethod);

    List<LoginPreference> findByTwoFactorEnabled(Boolean twoFactorEnabled);

    List<LoginPreference> findByBiometricEnabled(Boolean biometricEnabled);

    @Query("SELECT COUNT(lp) FROM LoginPreference lp WHERE lp.primaryMethod = :primaryMethod OR lp.secondaryMethod = :secondaryMethod")
    Long countByPrimaryMethodOrSecondaryMethod(
            @Param("primaryMethod") LoginPreference.AuthenticationMethod primaryMethod,
            @Param("secondaryMethod") LoginPreference.AuthenticationMethod secondaryMethod);

    List<LoginPreference> findByRememberDevice(Boolean rememberDevice);

    @Query("SELECT lp FROM LoginPreference lp WHERE lp.user.id = :userId AND lp.twoFactorEnabled = true")
    Optional<LoginPreference> findByUserIdWithTwoFactorEnabled(@Param("userId") Long userId);

    @Query("SELECT lp FROM LoginPreference lp WHERE lp.user.id = :userId AND lp.biometricEnabled = true")
    Optional<LoginPreference> findByUserIdWithBiometricEnabled(@Param("userId") Long userId);

    @Query("SELECT lp FROM LoginPreference lp WHERE lp.sessionTimeoutMinutes < :timeout")
    List<LoginPreference> findBySessionTimeoutLessThan(@Param("timeout") Integer timeout);

    @Query("SELECT lp FROM LoginPreference lp WHERE lp.passwordExpiresAt < :date")
    List<LoginPreference> findExpiredPasswords(@Param("date") LocalDateTime date);

    @Query("SELECT lp FROM LoginPreference lp WHERE lp.accountLockedUntil > :currentTime")
    List<LoginPreference> findLockedAccounts(@Param("currentTime") LocalDateTime currentTime);

    @Query("SELECT COUNT(lp) FROM LoginPreference lp WHERE lp.twoFactorEnabled = true")
    Long countUsersWithTwoFactorEnabled();

    @Query("SELECT COUNT(lp) FROM LoginPreference lp WHERE lp.biometricEnabled = true")
    Long countUsersWithBiometricEnabled();

    // Additional methods needed by service implementation
    List<LoginPreference> findByPrimaryMethodOrSecondaryMethod(AuthenticationMethod primaryMethod,
            AuthenticationMethod secondaryMethod);

    List<LoginPreference> findByUser_IdAndBiometricEnabled(Long userId, Boolean biometricEnabled);

    Optional<LoginPreference> findByUser_IdAndPrimaryMethod(Long userId, AuthenticationMethod primaryMethod);

    Long countByUser_IdAndBiometricEnabled(Long userId, Boolean biometricEnabled);

    Long countByPrimaryMethod(AuthenticationMethod primaryMethod);
}