package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.model.request.UserCreationRequest;
import com.greenacademy.doan.model.request.UserUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final ProfileRepository profileRepository;

    public UserServiceImpl(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return profileRepository.findAll(pageable).map(UserResponse::fromEntity);
    }

    @Override
    public Page<UserResponse> getUsersByRole(String role, Pageable pageable) {
        return profileRepository.findByRole(Profile.Role.valueOf(role.toUpperCase()), pageable)
                .map(UserResponse::fromEntity);
    }

    // --- NEW SEARCH METHOD ---
    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        return profileRepository
            .findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                keyword, keyword, keyword, keyword, pageable)
            .map(UserResponse::fromEntity);
    }
    }

    @Override
    public UserResponse changeUserRole(Integer userId, String newRole) {
        // Dummy implementation
        throw new UnsupportedOperationException("changeUserRole not yet implemented");
    }

    @Override
    public UserResponse updateUser(Integer userId, UserUpdateRequest request) {
        // Dummy implementation
        throw new UnsupportedOperationException("updateUser not yet implemented");
    }

    @Override
    public UserResponse createUser(UserCreationRequest request) {
        // Dummy implementation
        throw new UnsupportedOperationException("createUser not yet implemented");
    }
}
