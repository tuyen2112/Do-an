package com.greenacademy.doan.service;

import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.model.request.LoginRequest;
import com.greenacademy.doan.model.request.UserCreationRequest;
import com.greenacademy.doan.model.response.JwtAuthenticationResponse;

public interface AuthService {

    /**
     * Đăng ký tài khoản mới cho user.
     * @param request Thông tin đăng ký (username, email, password, fullName, phone)
     * @return Profile đã tạo
     */
    Profile signup(UserCreationRequest request);

    /**
     * Xác thực user và trả về JWT tokens.
     * @param request Chứa username và password
     * @return Response object với access token, refresh token và thông tin user
     */
    JwtAuthenticationResponse login(LoginRequest request);

    /**
     * Làm mới access token từ refresh token.
     * @param refreshToken Refresh token hiện tại
     * @return Response object với access token mới
     */
    JwtAuthenticationResponse refreshToken(String refreshToken);

    /**
     * Đăng xuất user.
     * @param username Username của user cần đăng xuất
     */
    void logout(String username);

    /**
     * Kiểm tra tính hợp lệ của token.
     * @param token JWT token cần kiểm tra
     * @return true nếu token hợp lệ, false nếu không
     */
    boolean validateToken(String token);

    /**
     * Lấy thông tin user hiện tại.
     * @param username Username của user
     * @return Profile của user
     */
    Profile getCurrentUser(String username);

    /**
     * Đổi mật khẩu cho user.
     * @param username Username của user
     * @param oldPassword Mật khẩu cũ
     * @param newPassword Mật khẩu mới
     * @return true nếu đổi thành công, false nếu thất bại
     */
    boolean changePassword(String username, String oldPassword, String newPassword);
}