package com.greenacademy.doan.model.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import com.greenacademy.doan.domain.Product;
import com.greenacademy.doan.domain.ProductVariant;

@Data
@Builder // Sử dụng Builder pattern để tạo đối tượng
public class ProductResponse {
    private Integer productId;
    private String productName;
    private String category;
    private String brands;
    private String description;
    private String imageUrl;
    private Boolean isActive;
    private List<ProductVariantResponse> variants;

    public static ProductResponse fromEntity(Product product) {
        // Lấy ảnh từ variant đầu tiên nếu có
        String imageUrl = null;
        if (product.getVariants() != null && !product.getVariants().isEmpty()) {
            imageUrl = product.getVariants().iterator().next().getImageUrl();
        }

        return ProductResponse.builder()
                .productId(product.getId())
                .productName(product.getProductName())
                .category(product.getCategory())
                .brands(product.getBrands())
                .description(product.getDescription())
                .imageUrl(imageUrl)
                .isActive(product.getIsActive())
                .variants(product.getVariants() == null ? null : product.getVariants().stream()
                        .map(variant -> ProductVariantResponse.builder()
                                .id(variant.getId())
                                .color(variant.getColor())
                                .imageUrl(variant.getImageUrl())
                                .stock(variant.getStock())
                                .expiryDate(getExpiryDateString(variant))
                                .netWeight(variant.getNetWeight())
                                .sku(variant.getSku())
                                .price(variant.getPrice())
                                .build())
                        .toList())
                .build();
    }

    private static String getExpiryDateString(ProductVariant variant) {
        return variant.getExpiryDate() != null ? variant.getExpiryDate().toString() : null;
    }
}