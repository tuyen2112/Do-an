package com.greenacademy.doan.api;

import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.model.request.LoginRequest;
import com.greenacademy.doan.model.response.JwtAuthenticationResponse;
import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Xác thực người dùng và trả về JWT token.
     * @param request Chứa username và password.
     * @return ResponseEntity chứa token và refresh token.
     */


    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}