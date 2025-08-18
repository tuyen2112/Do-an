package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.PasswordResetRequest;
import com.greenacademy.doan.model.request.PasswordResetConfirmRequest;
import com.greenacademy.doan.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/password-reset")
@RequiredArgsConstructor
public class PasswordResetController {
    private final ProfileService profileService;

    @PostMapping("/request")
    public ResponseEntity<String> requestReset(@Valid @RequestBody PasswordResetRequest request) {
        profileService.sendResetToken(request.getEmail());
        return ResponseEntity.ok("Reset token sent to email.");
    }

    @PostMapping("/confirm")
    public ResponseEntity<String> confirmReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        profileService.resetPasswordWithToken(request.getResetToken(), request.getNewPassword());
        return ResponseEntity.ok("Password reset successful.");
    }
}
