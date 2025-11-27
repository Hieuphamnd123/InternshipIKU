package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.UserResponse;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.UnauthorizedException;
import com.example.taskmanagement.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Kiểm tra user có role ADMIN không
    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
    }

    // Get all users (admin only)
    public List<UserResponse> getAllUsers() {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to view all users");
            throw new UnauthorizedException("Only admin can view all users");
        }
        logger.info("Admin retrieving all users");
        List<User> users = userRepository.findAll();
        logger.info("Retrieved {} users", users.size());
        return users.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get user by ID (admin only)
    public UserResponse getUserById(Long userId) {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to view user ID: {}", userId);
            throw new UnauthorizedException("Only admin can view user details");
        }
        logger.info("Admin retrieving user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });
        logger.info("User retrieved successfully: {}", userId);
        return convertToResponse(user);
    }

    // Update user (admin only)
    public UserResponse updateUser(Long userId, String email) {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to update user ID: {}", userId);
            throw new UnauthorizedException("Only admin can update users");
        }
        logger.info("Admin updating user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found for update: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });
        
        if (email != null && !email.isEmpty()) {
            user.setEmail(email);
        }
        
        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully: {}", userId);
        return convertToResponse(updatedUser);
    }

    // Delete user (admin only)
    public void deleteUser(Long userId) {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to delete user ID: {}", userId);
            throw new UnauthorizedException("Only admin can delete users");
        }
        logger.info("Admin deleting user ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found for delete: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });
        
        userRepository.delete(user);
        logger.info("User deleted successfully: {}", userId);
    }

    // Get current user info
    public UserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Retrieving profile for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("User not found: {}", username);
                    return new ResourceNotFoundException("User not found");
                });
        logger.info("Profile retrieved successfully for user: {}", username);
        return convertToResponse(user);
    }

    // Convert User entity to UserResponse DTO
    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles().stream()
                        .map(role -> role.getName().toString())
                        .collect(Collectors.toSet())
        );
    }
}
