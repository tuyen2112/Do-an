package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DiscountRequest {
    @NotBlank(message = "Discount code cannot be blank")
    private String code;
}