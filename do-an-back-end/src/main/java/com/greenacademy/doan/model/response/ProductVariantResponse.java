package com.greenacademy.doan.model.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProductVariantResponse {
    private Integer id;
    private String color;
    private String imageUrl;
    private Integer stock;
    private String expiryDate; // Đổi từ LocalDate sang String
    private String netWeight;
    private String sku;
    private BigDecimal price;
}