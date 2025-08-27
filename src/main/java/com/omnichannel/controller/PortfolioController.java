package com.omnichannel.controller;

import java.math.BigDecimal;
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

import com.omnichannel.model.entity.Portfolio;
import com.omnichannel.model.entity.Portfolio.PortfolioStatus;
import com.omnichannel.service.PortfolioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/portfolios")
@Tag(name = "Portfolio Management", description = "APIs for managing investment portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    // Basic CRUD operations
    @PostMapping
    public ResponseEntity<Portfolio> createPortfolio(@Valid @RequestBody Portfolio portfolio) {
        try {
            Portfolio createdPortfolio = portfolioService.createPortfolio(portfolio);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPortfolio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Portfolio> getPortfolioById(@PathVariable Long id) {
        Optional<Portfolio> portfolio = portfolioService.getPortfolioById(id);
        return portfolio.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Portfolio> updatePortfolio(@PathVariable Long id, @Valid @RequestBody Portfolio portfolio) {
        try {
            portfolio.setId(id);
            Portfolio updatedPortfolio = portfolioService.updatePortfolio(portfolio);
            return ResponseEntity.ok(updatedPortfolio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePortfolio(@PathVariable Long id) {
        try {
            portfolioService.deletePortfolio(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<Portfolio>> getAllPortfolios(Pageable pageable) {
        Page<Portfolio> portfolios = portfolioService.getAllPortfolios(pageable);
        return ResponseEntity.ok(portfolios);
    }

    // Business logic methods
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Portfolio>> getPortfoliosByUserId(@PathVariable Long userId) {
        List<Portfolio> portfolios = portfolioService.getPortfoliosByUserId(userId);
        return ResponseEntity.ok(portfolios);
    }

    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<Portfolio>> getActivePortfoliosByUserId(@PathVariable Long userId) {
        List<Portfolio> portfolios = portfolioService.getActivePortfoliosByUserId(userId);
        return ResponseEntity.ok(portfolios);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Portfolio>> getPortfoliosByStatus(@PathVariable PortfolioStatus status) {
        List<Portfolio> portfolios = portfolioService.getPortfoliosByStatus(status);
        return ResponseEntity.ok(portfolios);
    }

    @GetMapping("/value-range")
    public ResponseEntity<List<Portfolio>> getPortfoliosByTotalValueRange(@RequestParam BigDecimal minValue,
            @RequestParam BigDecimal maxValue) {
        List<Portfolio> portfolios = portfolioService.getPortfoliosByTotalValueRange(minValue, maxValue);
        return ResponseEntity.ok(portfolios);
    }

    @GetMapping("/user/{userId}/name/{portfolioName}")
    public ResponseEntity<Portfolio> getPortfolioByUserIdAndName(@PathVariable Long userId,
            @PathVariable String portfolioName) {
        Optional<Portfolio> portfolio = portfolioService.getPortfolioByUserIdAndName(userId, portfolioName);
        return portfolio.map(p -> ResponseEntity.ok(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}/total-value")
    public ResponseEntity<BigDecimal> getTotalPortfolioValueByUserId(@PathVariable Long userId) {
        BigDecimal totalValue = portfolioService.getTotalPortfolioValueByUserId(userId);
        return ResponseEntity.ok(totalValue);
    }

    @GetMapping("/user/{userId}/count/active")
    public ResponseEntity<Long> countActivePortfoliosByUserId(@PathVariable Long userId) {
        Long count = portfolioService.countActivePortfoliosByUserId(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/average-value")
    public ResponseEntity<BigDecimal> getAveragePortfolioValue() {
        BigDecimal averageValue = portfolioService.getAveragePortfolioValue();
        return ResponseEntity.ok(averageValue);
    }

    // Portfolio management operations
    @PutMapping("/{id}/activate")
    public ResponseEntity<Portfolio> activatePortfolio(@PathVariable Long id) {
        try {
            Portfolio portfolio = portfolioService.activatePortfolio(id);
            return ResponseEntity.ok(portfolio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Portfolio> deactivatePortfolio(@PathVariable Long id) {
        try {
            Portfolio portfolio = portfolioService.deactivatePortfolio(id);
            return ResponseEntity.ok(portfolio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/value")
    public ResponseEntity<Portfolio> updatePortfolioValue(@PathVariable Long id, @RequestParam BigDecimal newValue) {
        try {
            Portfolio portfolio = portfolioService.updatePortfolioValue(id, newValue);
            return ResponseEntity.ok(portfolio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Maker-checker operations
    @PostMapping("/requests")
    public ResponseEntity<String> requestPortfolioCreation(@Valid @RequestBody Portfolio portfolio,
            @RequestParam Long requesterId) {
        try {
            String requestId = portfolioService.requestPortfolioCreation(portfolio, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/requests")
    public ResponseEntity<String> requestPortfolioUpdate(@PathVariable Long id, @Valid @RequestBody Portfolio portfolio,
            @RequestParam Long requesterId) {
        try {
            portfolio.setId(id);
            String requestId = portfolioService.requestPortfolioUpdate(portfolio, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}/requests")
    public ResponseEntity<String> requestPortfolioDeletion(@PathVariable Long id, @RequestParam Long requesterId) {
        try {
            String requestId = portfolioService.requestPortfolioDeletion(id, requesterId);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}