package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.PasswordChangeRequest;
import com.greenacademy.doan.model.request.ProfileUpdateRequest;
import com.greenacademy.doan.model.response.UserResponse;

public interface ProfileService {

    /**
     * Gets the profile information of the currently authenticated user.
     *
     * @return A DTO containing the user's profile details.
     */
    UserResponse getCurrentUserProfile();

    /**
     * Updates the profile information of the currently authenticated user.
     *
     * @param request A DTO containing the fields to be updated.
     * @return A DTO with the updated profile details.
     */
    UserResponse updateUserProfile(ProfileUpdateRequest request);

    /**
     * Changes the password for the currently authenticated user.
     *
     * @param request A DTO containing the current and new password.
     */
    void changePassword(PasswordChangeRequest request);

    /**
     * Sends a password reset token to the user's email.
     *
     * @param email The email of the user.
     */
    void sendResetToken(String email);

    /**
     * Resets the password using the provided reset token.
     *
     * @param resetToken The reset token.
     * @param newPassword The new password.
     */
    void resetPasswordWithToken(String resetToken, String newPassword);
}