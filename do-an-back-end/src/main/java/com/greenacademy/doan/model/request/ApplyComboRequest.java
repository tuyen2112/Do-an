package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

public class ApplyComboRequest {
    @NotBlank(message = "Combo code cannot be blank")
    private String comboCode;
}