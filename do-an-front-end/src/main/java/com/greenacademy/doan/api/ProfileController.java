package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.PasswordChangeRequest;
import com.greenacademy.doan.model.request.ProfileUpdateRequest;
import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // All endpoints here require authentication
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUserProfile() {
        return ResponseEntity.ok(profileService.getCurrentUserProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateUserProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(profileService.updateUserProfile(request));
    }

    @PutMapping("/password")
    public ResponseEntity<String> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        profileService.changePassword(request);
        return ResponseEntity.ok("Password changed successfully.");
    }
}