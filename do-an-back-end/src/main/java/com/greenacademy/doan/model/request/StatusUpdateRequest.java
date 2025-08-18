package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    @NotBlank(message = "New status cannot be blank")
    private String newStatus;
}