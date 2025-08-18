package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeRoleRequest {
    @NotBlank(message = "New role cannot be blank")
    private String newRole;
}