package com.omnichannel.service.impl;

import com.omnichannel.model.entity.Portfolio;
import com.omnichannel.model.entity.Portfolio.PortfolioStatus;
import com.omnichannel.repository.PortfolioRepository;
import com.omnichannel.service.PortfolioService;
import com.omnichannel.service.MakerCheckerService;

import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Transactional
public class PortfolioServiceImpl implements PortfolioService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioServiceImpl.class);

    private PortfolioRepository portfolioRepository;
    private MakerCheckerService makerCheckerService;

    @Override
    @Transactional
    public Portfolio createPortfolio(Portfolio portfolio) {
        log.info("Creating portfolio: {}", portfolio.getPortfolioName());

        validatePortfolio(portfolio);

        portfolio.setStatus(PortfolioStatus.ACTIVE);
        portfolio.setCreatedAt(LocalDateTime.now());
        portfolio.setUpdatedAt(LocalDateTime.now());

        if (portfolio.getTotalValue() == null) {
            portfolio.setTotalValue(BigDecimal.ZERO);
        }

        if (portfolio.getTotalCost() == null) {
            portfolio.setTotalCost(BigDecimal.ZERO);
        }

        portfolio.calculatePerformance();

        Portfolio savedPortfolio = portfolioRepository.save(portfolio);
        log.info("Portfolio created successfully with ID: {}", savedPortfolio.getId());

        return savedPortfolio;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Portfolio> getPortfolioById(Long id) {
        log.debug("Fetching portfolio by ID: {}", id);
        return portfolioRepository.findById(id);
    }

    @Override
    @Transactional
    public Portfolio updatePortfolio(Portfolio portfolio) {
        log.info("Updating portfolio: {}", portfolio.getPortfolioName());

        validatePortfolioForUpdate(portfolio);

        Optional<Portfolio> existingPortfolio = portfolioRepository.findById(portfolio.getId());
        if (existingPortfolio.isEmpty()) {
            throw new IllegalArgumentException("Portfolio not found with ID: " + portfolio.getId());
        }

        portfolio.setUpdatedAt(LocalDateTime.now());
        portfolio.calculatePerformance();

        Portfolio savedPortfolio = portfolioRepository.save(portfolio);
        log.info("Portfolio updated successfully: {}", savedPortfolio.getPortfolioName());

        return savedPortfolio;
    }

    @Override
    @Transactional
    public void deletePortfolio(Long id) {
        log.info("Deleting portfolio with ID: {}", id);

        Optional<Portfolio> portfolio = portfolioRepository.findById(id);
        if (portfolio.isEmpty()) {
            throw new IllegalArgumentException("Portfolio not found with ID: " + id);
        }

        portfolioRepository.deleteById(id);
        log.info("Portfolio deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Portfolio> getAllPortfolios(Pageable pageable) {
        log.debug("Fetching all portfolios with pagination");
        return portfolioRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Portfolio> getPortfoliosByUserId(Long userId) {
        log.debug("Fetching portfolios by user ID: {}", userId);
        return portfolioRepository.findByUser_Id(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Portfolio> getActivePortfoliosByUserId(Long userId) {
        log.debug("Fetching active portfolios by user ID: {}", userId);
        return portfolioRepository.findActivePortfoliosByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Portfolio> getPortfoliosByStatus(PortfolioStatus status) {
        log.debug("Fetching portfolios by status: {}", status);
        return portfolioRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Portfolio> getPortfoliosByTotalValueRange(BigDecimal minValue, BigDecimal maxValue) {
        log.debug("Fetching portfolios by total value range: {} - {}", minValue, maxValue);
        return portfolioRepository.findByTotalValueRange(minValue, maxValue);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Portfolio> getPortfolioByUserIdAndName(Long userId, String portfolioName) {
        log.debug("Fetching portfolio by user ID: {} and name: {}", userId, portfolioName);
        return portfolioRepository.findByUser_IdAndPortfolioName(userId, portfolioName);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPortfolioValueByUserId(Long userId) {
        log.debug("Calculating total portfolio value for user ID: {}", userId);
        BigDecimal total = portfolioRepository.getTotalPortfolioValueByUserId(userId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public Long countActivePortfoliosByUserId(Long userId) {
        log.debug("Counting active portfolios for user ID: {}", userId);
        return portfolioRepository.countActivePortfoliosByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAveragePortfolioValue() {
        log.debug("Calculating average portfolio value");
        BigDecimal average = portfolioRepository.getAveragePortfolioValue();
        return average != null ? average : BigDecimal.ZERO;
    }

    @Override
    @Transactional
    public Portfolio activatePortfolio(Long portfolioId) {
        log.info("Activating portfolio: {}", portfolioId);

        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found: " + portfolioId));

        portfolio.setStatus(PortfolioStatus.ACTIVE);
        portfolio.setUpdatedAt(LocalDateTime.now());

        Portfolio savedPortfolio = portfolioRepository.save(portfolio);
        log.info("Portfolio activated successfully: {}", portfolioId);

        return savedPortfolio;
    }

    @Override
    @Transactional
    public Portfolio deactivatePortfolio(Long portfolioId) {
        log.info("Deactivating portfolio: {}", portfolioId);

        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found: " + portfolioId));

        portfolio.setStatus(PortfolioStatus.INACTIVE);
        portfolio.setUpdatedAt(LocalDateTime.now());

        Portfolio savedPortfolio = portfolioRepository.save(portfolio);
        log.info("Portfolio deactivated successfully: {}", portfolioId);

        return savedPortfolio;
    }

    @Override
    @Transactional
    public Portfolio updatePortfolioValue(Long portfolioId, BigDecimal newValue) {
        log.info("Updating portfolio value for portfolio: {} to: {}", portfolioId, newValue);

        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found: " + portfolioId));

        if (newValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Portfolio value cannot be negative");
        }

        portfolio.setTotalValue(newValue);
        portfolio.setUpdatedAt(LocalDateTime.now());
        portfolio.calculatePerformance();

        Portfolio savedPortfolio = portfolioRepository.save(portfolio);
        log.info("Portfolio value updated successfully for portfolio: {}", portfolioId);

        return savedPortfolio;
    }

    @Override
    @Transactional
    public String requestPortfolioCreation(Portfolio portfolio, Long requesterId) {
        log.info("Requesting portfolio creation by requester: {}", requesterId);

        validatePortfolio(portfolio);

        return makerCheckerService.createRequest(
                "PORTFOLIO_CREATE",
                "Portfolio",
                null,
                portfolio,
                requesterId,
                "Create new portfolio: " + portfolio.getPortfolioName());
    }

    @Override
    @Transactional
    public String requestPortfolioUpdate(Portfolio portfolio, Long requesterId) {
        log.info("Requesting portfolio update by requester: {}", requesterId);

        validatePortfolioForUpdate(portfolio);

        return makerCheckerService.createRequest(
                "PORTFOLIO_UPDATE",
                "Portfolio",
                portfolio.getId().toString(),
                portfolio,
                requesterId,
                "Update portfolio: " + portfolio.getPortfolioName());
    }

    @Override
    @Transactional
    public String requestPortfolioDeletion(Long portfolioId, Long requesterId) {
        log.info("Requesting portfolio deletion by requester: {}", requesterId);

        Optional<Portfolio> portfolio = portfolioRepository.findById(portfolioId);
        if (portfolio.isEmpty()) {
            throw new IllegalArgumentException("Portfolio not found: " + portfolioId);
        }

        return makerCheckerService.createRequest(
                "PORTFOLIO_DELETE",
                "Portfolio",
                portfolioId.toString(),
                null,
                requesterId,
                "Delete portfolio: " + portfolio.get().getPortfolioName());
    }

    @Override
    public void validatePortfolio(Portfolio portfolio) {
        if (portfolio == null) {
            throw new IllegalArgumentException("Portfolio cannot be null");
        }

        if (portfolio.getPortfolioName() == null || portfolio.getPortfolioName().trim().isEmpty()) {
            throw new IllegalArgumentException("Portfolio name is required");
        }

        if (portfolio.getUser() == null) {
            throw new IllegalArgumentException("User is required");
        }

        if (portfolio.getType() == null) {
            throw new IllegalArgumentException("Portfolio type is required");
        }

        if (portfolio.getCurrency() == null || portfolio.getCurrency().trim().isEmpty()) {
            throw new IllegalArgumentException("Currency is required");
        }

        if (portfolio.getTotalValue() != null && portfolio.getTotalValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total value cannot be negative");
        }

        if (portfolio.getTotalCost() != null && portfolio.getTotalCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total cost cannot be negative");
        }
    }

    @Override
    public void validatePortfolioForUpdate(Portfolio portfolio) {
        validatePortfolio(portfolio);

        if (portfolio.getId() == null) {
            throw new IllegalArgumentException("Portfolio ID is required for update");
        }
    }
}