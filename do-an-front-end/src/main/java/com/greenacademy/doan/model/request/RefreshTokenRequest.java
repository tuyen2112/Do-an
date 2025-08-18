package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model cho việc refresh token.
 * Chứa refresh token hiện tại để lấy access token mới.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequest {

    /**
     * Refresh token hiện tại.
     * Token này được sử dụng để lấy access token mới mà không cần đăng nhập lại.
     */
    @NotBlank(message = "Refresh token không được để trống")
    private String refreshToken;
} 