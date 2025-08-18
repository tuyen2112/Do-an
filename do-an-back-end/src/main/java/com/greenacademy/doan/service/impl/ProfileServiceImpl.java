package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.PasswordChangeRequest;
import com.greenacademy.doan.model.request.ProfileUpdateRequest;
import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    /**
     * A helper method to get the current user's profile entity.
     */
    private Profile getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return profileRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found. Please log in again."));
    }

    @Override
    public UserResponse getCurrentUserProfile() {
        return UserResponse.fromEntity(getCurrentUser());
    }

    @Override
    @Transactional
    public UserResponse updateUserProfile(ProfileUpdateRequest request) {
        Profile currentUser = getCurrentUser();

        // Update basic profile fields if they are provided
        if (StringUtils.hasText(request.getFullName())) {
            currentUser.setFullName(request.getFullName());
        }
        if (StringUtils.hasText(request.getPhone())) {
            currentUser.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getAddress())) {
            currentUser.setAddress(request.getAddress());
        }

        Profile updatedProfile = profileRepository.save(currentUser);
        return UserResponse.fromEntity(updatedProfile);
    }

    @Override
    @Transactional
    public void changePassword(PasswordChangeRequest request) {
        Profile currentUser = getCurrentUser();

        // 1. Verify the current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect current password.");
        }

        // 2. Encode and set the new password
        currentUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        profileRepository.save(currentUser);
    }

    @Override
    @Transactional
    public void sendResetToken(String email) {
        // Tìm user theo email
        Profile profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với email: " + email));

        // Sinh mã reset token ngẫu nhiên
        String token = java.util.UUID.randomUUID().toString();
        profile.setResetToken(token);
        profile.setResetTokenExpiry(java.time.Instant.now().plusSeconds(15L * 60L)); // 15 phút
        profileRepository.save(profile);

        // Gửi email chứa mã reset
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
            helper.setSubject("Mã xác thực đặt lại mật khẩu");
            helper.setText("Mã xác thực của bạn là: " + token + "\nMã này có hiệu lực trong 15 phút.", false);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Không thể gửi email xác thực: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void resetPasswordWithToken(String resetToken, String newPassword) {
        Profile profile = profileRepository.findByResetToken(resetToken)
                .orElseThrow(() -> new ResourceNotFoundException("Reset token không hợp lệ."));
        if (profile.getResetTokenExpiry() == null || profile.getResetTokenExpiry().isBefore(java.time.Instant.now())) {
            throw new IllegalArgumentException("Reset token đã hết hạn.");
        }
        profile.setPasswordHash(passwordEncoder.encode(newPassword));
        profile.setResetToken(null);
        profile.setResetTokenExpiry(null);
        profileRepository.save(profile);
    }
}