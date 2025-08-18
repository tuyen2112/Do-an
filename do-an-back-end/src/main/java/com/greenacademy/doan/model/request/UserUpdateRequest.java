package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {
    @Size(min = 3, max = 50)
    private String username;

    @Size(min = 2, max = 100)
    private String fullName;

    @Email
    private String email;

    @Size(min = 10, max = 15)
    private String phone;

    private String address;

    private String role;    // Nếu muốn cho phép đổi role
//    private String status;  // Nếu muốn cho phép đổi trạng thái
}