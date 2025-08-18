package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CustomerTierRequest {
    @NotBlank(message = "Tier name is required")
    private String tierName;

    @NotNull(message = "Minimum points are required")
    @Min(value = 0, message = "Minimum points cannot be negative")
    private Integer minPoints;

    @NotNull(message = "Discount percent is required")
    @DecimalMin(value = "0.0", message = "Discount percent cannot be negative")
    private BigDecimal discountPercent;
}