package com.greenacademy.doan.api;

import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.model.request.LoginRequest;
import com.greenacademy.doan.model.request.RefreshTokenRequest;
import com.greenacademy.doan.model.request.UserCreationRequest;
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

    /**
     * Đăng ký một tài khoản người dùng mới.
     * @param request Chứa thông tin cần thiết để tạo người dùng mới.
     * @return ResponseEntity chứa thông tin người dùng đã được tạo (không bao gồm mật khẩu).
     */
    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signup(@Valid @RequestBody UserCreationRequest request) {
        // Gọi service để xử lý logic tạo người dùng
        Profile newUser = authService.signup(request);

        // Chuyển đổi Entity sang DTO Response để trả về cho client
        UserResponse userResponse = UserResponse.fromEntity(newUser);

        // Trả về response với status 201 CREATED
        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtAuthenticationResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

}