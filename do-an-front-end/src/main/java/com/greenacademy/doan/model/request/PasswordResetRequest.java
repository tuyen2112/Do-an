package com.greenacademy.doan.model.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetRequest {
    // Chỉ gửi qua email
    private String email;
}
