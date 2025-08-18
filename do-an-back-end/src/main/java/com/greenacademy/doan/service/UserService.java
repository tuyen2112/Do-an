package com.greenacademy.doan.service;

import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.model.request.UserCreationRequest;
import com.greenacademy.doan.model.request.UserUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface for services related to User management.
 */
public interface UserService {
    /**
     * Searches users by keyword (username, email, fullName, phone).
     * @param keyword The search keyword.
     * @param pageable Pagination information.
     * @return A page of UserResponse DTOs.
     */
    Page<UserResponse> searchUsers(String keyword, Pageable pageable);

    /**
     * Gets a paginated list of all users in the system.
     *
     * @param pageable Pagination information.
     * @return A page of UserResponse DTOs.
     */
    Page<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Changes the role of a specific user.
     *
     * @param userId   The ID of the user whose role is to be changed.
     * @param newRole  The new role as a string (e.g., "staff", "admin").
     * @return A DTO of the user with the updated role.
     */
    UserResponse changeUserRole(Integer userId, String newRole);

    /**
     * Updates an existing user's information.
     *
     * @param userId The ID of the user to update.
     * @param request The update request containing new user data.
     * @return A DTO of the updated user.
     */
    UserResponse updateUser(Integer userId, UserUpdateRequest request);

    /**
     * Creates a new user.
     *
     * @param request The creation request containing user data.
     * @return A DTO of the created user.
     */
    UserResponse createUser(UserCreationRequest request);

    /**
     * Gets a paginated list of users by role.
     *
     * @param role The role to filter by.
     * @param pageable Pagination information.
     * @return A page of UserResponse DTOs.
     */
    Page<UserResponse> getUsersByRole(String role, Pageable pageable);
}