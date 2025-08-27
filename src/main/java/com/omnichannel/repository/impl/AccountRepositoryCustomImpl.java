package com.omnichannel.repository.impl;

import com.omnichannel.model.entity.Account;
import com.omnichannel.repository.AccountRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@AllArgsConstructor
public class AccountRepositoryCustomImpl implements AccountRepositoryCustom {

    private static final Logger log = LoggerFactory.getLogger(AccountRepositoryCustomImpl.class);

    private EntityManager entityManager;

    @Override
    public List<Account> findActiveAccountsByUserIdWithEntityManager(Long userId) {
        log.debug("Finding active accounts for user ID: {} using EntityManager", userId);

        // Create the JPQL query using EntityManager
        String jpql = "SELECT a FROM Account a WHERE a.user.id = :userId AND a.status = 'ACTIVE'";

        // Create TypedQuery for type safety
        TypedQuery<Account> query = entityManager.createQuery(jpql, Account.class);

        // Set parameters
        query.setParameter("userId", userId);

        // Set query timeout (10 seconds)
        query.setHint("jakarta.persistence.query.timeout", 5000);

        // Optional: Set max results if needed
        // query.setMaxResults(100);

//        try {
//            Thread.sleep(10000);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }

        // Execute and return results
        List<Account> results = query.getResultList();

        log.debug("Found {} active accounts for user ID: {}", results.size(), userId);

        return results;
    }
}