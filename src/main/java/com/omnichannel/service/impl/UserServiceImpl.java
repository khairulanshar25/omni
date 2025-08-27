package com.omnichannel.service.impl;

import com.omnichannel.model.entity.User;
import com.omnichannel.model.entity.User.UserRole;
import com.omnichannel.model.entity.User.UserStatus;
import com.omnichannel.repository.UserRepository;
import com.omnichannel.service.UserService;
import com.omnichannel.service.MakerCheckerService;

import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private UserRepository userRepository;
    private MakerCheckerService makerCheckerService;

    @Override
    @Transactional
    public User createUser(User user) {
        log.info("Creating user: {}", user.getUserId());

        validateUser(user);

        if (!isUserIdAvailable(user.getUserId())) {
            throw new IllegalArgumentException("User ID already exists: " + user.getUserId());
        }

        if (!isEmailAvailable(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }

        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return savedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        log.debug("Fetching user by ID: {}", id);
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByUserId(String userId) {
        log.debug("Fetching user by user ID: {}", userId);
        return userRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        log.debug("Fetching user by email: {}", email);
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        log.info("Updating user: {}", user.getUserId());

        validateUserForUpdate(user);

        Optional<User> existingUser = userRepository.findById(user.getId());
        if (existingUser.isEmpty()) {
            throw new IllegalArgumentException("User not found with ID: " + user.getId());
        }

        user.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        log.info("User updated successfully: {}", savedUser.getUserId());

        return savedUser;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("User not found with ID: " + id);
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users with pagination");
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(UserRole role) {
        log.debug("Fetching users by role: {}", role);
        return userRepository.findByRole(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByStatus(UserStatus status) {
        log.debug("Fetching users by status: {}", status);
        return userRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getActiveUsersByRole(UserRole role) {
        log.debug("Fetching active users by role: {}", role);
        return userRepository.findActiveUsersByRole(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchUsersByName(String name) {
        log.debug("Searching users by name: {}", name);
        return userRepository.findByNameContaining(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countActiveUsersByRole(UserRole role) {
        log.debug("Counting active users by role: {}", role);
        return userRepository.countActiveUsersByRole(role);
    }

    @Override
    @Transactional
    public User activateUser(Long userId) {
        log.info("Activating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setStatus(UserStatus.ACTIVE);
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("User activated successfully: {}", userId);

        return savedUser;
    }

    @Override
    @Transactional
    public User deactivateUser(Long userId) {
        log.info("Deactivating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setStatus(UserStatus.INACTIVE);
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("User deactivated successfully: {}", userId);

        return savedUser;
    }

    @Override
    @Transactional
    public User suspendUser(Long userId, String reason) {
        log.info("Suspending user: {} with reason: {}", userId, reason);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setStatus(UserStatus.SUSPENDED);
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("User suspended successfully: {}", userId);

        return savedUser;
    }

    @Override
    @Transactional
    public User updateUserRole(Long userId, UserRole newRole) {
        log.info("Updating user role: {} to {}", userId, newRole);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setRole(newRole);
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("User role updated successfully: {}", userId);

        return savedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserIdAvailable(String userId) {
        return !userRepository.existsByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public String requestUserCreation(User user, Long requesterId) {
        log.info("Requesting user creation by requester: {}", requesterId);

        validateUser(user);

        return makerCheckerService.createRequest(
                "USER_CREATE",
                "User",
                null,
                user,
                requesterId,
                "Create new user: " + user.getUserId());
    }

    @Override
    @Transactional
    public String requestUserUpdate(User user, Long requesterId) {
        log.info("Requesting user update by requester: {}", requesterId);

        validateUserForUpdate(user);

        return makerCheckerService.createRequest(
                "USER_UPDATE",
                "User",
                user.getId().toString(),
                user,
                requesterId,
                "Update user: " + user.getUserId());
    }

    @Override
    @Transactional
    public String requestUserDeletion(Long userId, Long requesterId) {
        log.info("Requesting user deletion by requester: {}", requesterId);

        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("User not found: " + userId);
        }

        return makerCheckerService.createRequest(
                "USER_DELETE",
                "User",
                userId.toString(),
                null,
                requesterId,
                "Delete user: " + user.get().getUserId());
    }

    @Override
    @Transactional
    public String requestUserRoleChange(Long userId, UserRole newRole, Long requesterId) {
        log.info("Requesting user role change by requester: {}", requesterId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        User updateRequest = new User();
        updateRequest.setId(userId);
        updateRequest.setRole(newRole);

        return makerCheckerService.createRequest(
                "USER_ROLE_CHANGE",
                "User",
                userId.toString(),
                updateRequest,
                requesterId,
                "Change user role to: " + newRole + " for user: " + user.getUserId());
    }

    @Override
    public void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }

        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }

        if (user.getRole() == null) {
            throw new IllegalArgumentException("User role is required");
        }

        // Email format validation
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    @Override
    public void validateUserForUpdate(User user) {
        validateUser(user);

        if (user.getId() == null) {
            throw new IllegalArgumentException("User ID is required for update");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canUserPerformAction(Long userId, String action) {
        Optional<User> user = userRepository.findById(userId);

        if (user.isEmpty() || user.get().getStatus() != UserStatus.ACTIVE) {
            return false;
        }

        // Implement role-based access control logic here
        UserRole userRole = user.get().getRole();

        switch (action) {
            case "CREATE_USER":
            case "UPDATE_USER":
            case "DELETE_USER":
                return userRole == UserRole.ADMIN;
            case "VIEW_USER":
                return true; // All active users can view
            case "APPROVE_REQUEST":
                return userRole == UserRole.CHECKER || userRole == UserRole.ADMIN;
            default:
                return false;
        }
    }
}