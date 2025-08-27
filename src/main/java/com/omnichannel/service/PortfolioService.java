package com.omnichannel.service;

import com.omnichannel.model.entity.Portfolio;
import com.omnichannel.model.entity.Portfolio.PortfolioStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PortfolioService {

    // Basic CRUD operations
    Portfolio createPortfolio(Portfolio portfolio);

    Optional<Portfolio> getPortfolioById(Long id);

    Portfolio updatePortfolio(Portfolio portfolio);

    void deletePortfolio(Long id);

    Page<Portfolio> getAllPortfolios(Pageable pageable);

    // Business logic methods
    List<Portfolio> getPortfoliosByUserId(Long userId);

    List<Portfolio> getActivePortfoliosByUserId(Long userId);

    List<Portfolio> getPortfoliosByStatus(PortfolioStatus status);

    List<Portfolio> getPortfoliosByTotalValueRange(BigDecimal minValue, BigDecimal maxValue);

    Optional<Portfolio> getPortfolioByUserIdAndName(Long userId, String portfolioName);

    BigDecimal getTotalPortfolioValueByUserId(Long userId);

    Long countActivePortfoliosByUserId(Long userId);

    BigDecimal getAveragePortfolioValue();

    // Portfolio management operations
    Portfolio activatePortfolio(Long portfolioId);

    Portfolio deactivatePortfolio(Long portfolioId);

    Portfolio updatePortfolioValue(Long portfolioId, BigDecimal newValue);

    // Maker-checker operations
    String requestPortfolioCreation(Portfolio portfolio, Long requesterId);

    String requestPortfolioUpdate(Portfolio portfolio, Long requesterId);

    String requestPortfolioDeletion(Long portfolioId, Long requesterId);

    // Validation methods
    void validatePortfolio(Portfolio portfolio);

    void validatePortfolioForUpdate(Portfolio portfolio);
}