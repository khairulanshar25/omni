package com.omnichannel.repository;

import com.omnichannel.model.entity.DigitalTokenPreference;
import com.omnichannel.model.entity.DigitalTokenPreference.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DigitalTokenPreferenceRepository extends JpaRepository<DigitalTokenPreference, Long> {

    List<DigitalTokenPreference> findByUserId(Long userId);

    List<DigitalTokenPreference> findByUserIdAndEnabled(Long userId, Boolean enabled);

    List<DigitalTokenPreference> findByTokenType(TokenType tokenType);

    Optional<DigitalTokenPreference> findByUserIdAndTokenType(Long userId, TokenType tokenType);

    List<DigitalTokenPreference> findByUserIdAndTokenTypeIn(Long userId, List<TokenType> tokenTypes);

    @Query("SELECT dtp FROM DigitalTokenPreference dtp WHERE dtp.user.id = :userId AND dtp.enabled = true")
    List<DigitalTokenPreference> findEnabledTokensByUserId(@Param("userId") Long userId);

    @Query("SELECT dtp FROM DigitalTokenPreference dtp WHERE dtp.tokenType = :tokenType AND dtp.enabled = true")
    List<DigitalTokenPreference> findEnabledTokensByType(@Param("tokenType") TokenType tokenType);

    @Query("SELECT COUNT(dtp) FROM DigitalTokenPreference dtp WHERE dtp.user.id = :userId AND dtp.enabled = true")
    Long countEnabledTokensByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT dtp.tokenType FROM DigitalTokenPreference dtp WHERE dtp.user.id = :userId AND dtp.enabled = true")
    List<TokenType> findEnabledTokenTypesByUserId(@Param("userId") Long userId);

    @Query("SELECT dtp FROM DigitalTokenPreference dtp WHERE dtp.user.id = :userId AND dtp.enabled = true")
    List<DigitalTokenPreference> findAutoAcceptEnabledByUserId(@Param("userId") Long userId);

    // Additional methods needed by service implementation
    Long countByUserIdAndEnabled(Long userId, Boolean enabled);

    Long countByTokenType(TokenType tokenType);
}