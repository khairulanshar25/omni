package com.omnichannel.repository;

import com.omnichannel.model.entity.Portfolio;
import com.omnichannel.model.entity.Portfolio.PortfolioStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    List<Portfolio> findByUser_Id(Long userId);

    List<Portfolio> findByUser_IdAndStatus(Long userId, PortfolioStatus status);

    List<Portfolio> findByStatus(PortfolioStatus status);

    Optional<Portfolio> findByUser_IdAndPortfolioName(Long userId, String portfolioName);

    List<Portfolio> findByPortfolioNameContaining(String portfolioName);

    @Query("SELECT p FROM Portfolio p WHERE p.user.id = :userId AND p.status = 'ACTIVE'")
    List<Portfolio> findActivePortfoliosByUserId(@Param("userId") Long userId);

    @Query("SELECT p FROM Portfolio p WHERE p.totalValue >= :minValue AND p.totalValue <= :maxValue")
    List<Portfolio> findByTotalValueRange(@Param("minValue") BigDecimal minValue,
            @Param("maxValue") BigDecimal maxValue);

    @Query("SELECT SUM(p.totalValue) FROM Portfolio p WHERE p.user.id = :userId AND p.status = 'ACTIVE'")
    BigDecimal getTotalPortfolioValueByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(p) FROM Portfolio p WHERE p.user.id = :userId AND p.status = 'ACTIVE'")
    Long countActivePortfoliosByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(p.totalValue) FROM Portfolio p WHERE p.status = 'ACTIVE'")
    BigDecimal getAveragePortfolioValue();
}