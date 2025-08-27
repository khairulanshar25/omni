package com.omnichannel.repository;

import com.omnichannel.model.entity.Account;
import java.util.List;

public interface AccountRepositoryCustom {

    /**
     * Find active accounts by user ID using EntityManager.createQuery()
     * 
     * @param userId the user ID
     * @return List of active accounts for the user
     */
    List<Account> findActiveAccountsByUserIdWithEntityManager(Long userId);
}