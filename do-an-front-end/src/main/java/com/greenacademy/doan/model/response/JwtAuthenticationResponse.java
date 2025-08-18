package com.greenacademy.doan.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO (Data Transfer Object) chứa response trả về sau khi xác thực thành công.
 * Bao gồm Access Token, Refresh Token và thông tin user.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtAuthenticationResponse {

    /**
     * Access Token: Một token JWT có thời hạn ngắn (ví dụ: 15-30 phút).
     * Client sẽ gửi token này trong header "Authorization" của mỗi request
     * để truy cập các API được bảo vệ.
     */
    private String token;

    /**
     * Refresh Token: Một token có thời hạn dài hơn (ví dụ: 7 ngày).
     * Client sẽ sử dụng token này để yêu cầu một Access Token mới khi nó hết hạn,
     * mà không cần người dùng phải đăng nhập lại.
     */
    private String refreshToken;

    /**
     * Loại token, mặc định là "Bearer".
     * Cho client biết cách định dạng header Authorization: "Authorization: Bearer <token>"
     */
    @Builder.Default
    private String tokenType = "Bearer";

    /**
     * Thời gian hết hạn của Access Token
     */
    private Instant tokenExpiresAt;

    /**
     * Thời gian hết hạn của Refresh Token
     */
    private Instant refreshTokenExpiresAt;

    /**
     * Thông tin user đã đăng nhập
     */
    private UserResponse user;
}