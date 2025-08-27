package com.omnichannel.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.omnichannel.repository.AccountRepositoryCustom;
import com.omnichannel.repository.impl.AccountRepositoryCustomImpl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;

@Configuration
@EnableJpaRepositories(basePackages = "com.omnichannel.repository")
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableTransactionManagement
public class DatabaseConfiguration {

    @Autowired
    @PersistenceContext
    private EntityManager entityManager;

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of("system"); // In a real application, this would return the current user
    }

    @Bean
    public AccountRepositoryCustom buildAccountRepositoryCustom() {
        return new AccountRepositoryCustomImpl(entityManager);
    }
}