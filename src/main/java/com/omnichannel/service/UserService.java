package com.omnichannel.service;

import com.omnichannel.model.entity.User;
import com.omnichannel.model.entity.User.UserRole;
import com.omnichannel.model.entity.User.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {

    // Basic CRUD operations
    User createUser(User user);

    Optional<User> getUserById(Long id);

    Optional<User> getUserByUserId(String userId);

    Optional<User> getUserByEmail(String email);

    User updateUser(User user);

    void deleteUser(Long id);

    Page<User> getAllUsers(Pageable pageable);

    // Business logic methods
    List<User> getUsersByRole(UserRole role);

    List<User> getUsersByStatus(UserStatus status);

    List<User> getActiveUsersByRole(UserRole role);

    List<User> searchUsersByName(String name);

    Long countActiveUsersByRole(UserRole role);

    // User management operations
    User activateUser(Long userId);

    User deactivateUser(Long userId);

    User suspendUser(Long userId, String reason);

    User updateUserRole(Long userId, UserRole newRole);

    boolean isUserIdAvailable(String userId);

    boolean isEmailAvailable(String email);

    // Maker-checker operations
    String requestUserCreation(User user, Long requesterId);

    String requestUserUpdate(User user, Long requesterId);

    String requestUserDeletion(Long userId, Long requesterId);

    String requestUserRoleChange(Long userId, UserRole newRole, Long requesterId);

    // Validation methods
    void validateUser(User user);

    void validateUserForUpdate(User user);

    boolean canUserPerformAction(Long userId, String action);
}