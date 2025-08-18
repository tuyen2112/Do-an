package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name must be less than 100 characters")
    private String productName;

    @NotBlank(message = "Category is required")
    @Size(max = 500, message = "Category must be less than 500 characters")
    private String category;

    @NotBlank(message = "Brand is required")
    @Size(max = 100, message = "Brand must be less than 100 characters")
    private String brands;

    private String description;

    private Boolean isActive;

    private List<ProductVariantRequest> variants;
}