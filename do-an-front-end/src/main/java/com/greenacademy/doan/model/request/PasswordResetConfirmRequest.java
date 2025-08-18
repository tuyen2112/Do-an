package com.greenacademy.doan.model.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetConfirmRequest {
    private String resetToken;
    private String newPassword;
    // Có thể bổ sung xác thực lại email/phone nếu cần
    private String emailOrPhone;
}
