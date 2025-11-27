package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.ApiResponse;
import com.example.taskmanagement.dto.UserResponse;
import com.example.taskmanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@Tag(name = "User Management", description = "Admin endpoints for managing users")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users (admin only)
    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve all users in the system (admin only)")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        logger.info("Admin request: Get all users");
        List<UserResponse> users = userService.getAllUsers();
        logger.info("Retrieved {} users", users.size());
        return ResponseEntity.ok(new ApiResponse<>(
                "Users retrieved successfully",
                true,
                users
        ));
    }

    // Get user by ID (admin only)
    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID", description = "Retrieve a specific user by ID (admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {
        logger.info("Admin request: Get user by ID: {}", userId);
        UserResponse user = userService.getUserById(userId);
        logger.info("User retrieved successfully: {}", userId);
        return ResponseEntity.ok(new ApiResponse<>(
                "User retrieved successfully",
                true,
                user
        ));
    }

    // Update user (admin only)
    @PutMapping("/{userId}")
    @Operation(summary = "Update user", description = "Update user email (admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request) {
        logger.info("Admin request: Update user ID: {}", userId);
        UserResponse user = userService.updateUser(userId, request.getEmail());
        logger.info("User updated successfully: {}", userId);
        return ResponseEntity.ok(new ApiResponse<>(
                "User updated successfully",
                true,
                user
        ));
    }

    // Delete user (admin only)
    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete user", description = "Delete a user account (admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        logger.info("Admin request: Delete user ID: {}", userId);
        userService.deleteUser(userId);
        logger.info("User deleted successfully: {}", userId);
        return ResponseEntity.ok(new ApiResponse<>(
                "User deleted successfully",
                true,
                null
        ));
    }

    // Get current user info
    @GetMapping("/profile/me")
    @Operation(summary = "Get current user profile", description = "Retrieve current logged-in user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUserProfile() {
        logger.info("Request: Get current user profile");
        UserResponse user = userService.getCurrentUser();
        logger.info("Profile retrieved successfully");
        return ResponseEntity.ok(new ApiResponse<>(
                "Profile retrieved successfully",
                true,
                user
        ));
    }

    // DTO for user update request
    public static class UserUpdateRequest {
        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không hợp lệ")
        private String email;

        public UserUpdateRequest() {}

        public UserUpdateRequest(String email) {
            this.email = email;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}
