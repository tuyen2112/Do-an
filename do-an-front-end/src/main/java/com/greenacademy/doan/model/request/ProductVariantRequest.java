package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductVariantRequest {
    @NotNull(message = "Color is required")
    @Size(max = 50, message = "Color must be less than 50 characters")
    private String color;

    private String imageUrl;

    @NotNull(message = "Stock is required")
    private Integer stock;

    private java.time.LocalDate expiryDate;

    @Size(max = 50)
    private String netWeight;

    @Size(max = 50)
    private String sku;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must be greater than or equal to 0")
    private BigDecimal price;
} 