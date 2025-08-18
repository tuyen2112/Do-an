package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO (Data Transfer Object) chứa dữ liệu để tạo hoặc cập nhật một sản phẩm.
 * Bao gồm các quy tắc xác thực (validation) cho từng trường.
 */
@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name must be less than 100 characters")
    private String productName;

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must be less than 100 characters")
    private String category;

    @NotBlank(message = "Brand is required")
    @Size(max = 100, message = "Brand must be less than 100 characters")
    private String brands;

    private String description;

    // --- CÁC TRƯỜNG BỔ SUNG ĐỂ HOÀN THIỆN ---

    /**
     * Trạng thái kích hoạt của sản phẩm.
     * true = hoạt động, false = không hoạt động
     * Mặc định là true khi được tạo trong service nếu không được cung cấp.
     */
    private Boolean isActive;

    // Thêm danh sách biến thể sản phẩm
    private List<ProductVariantRequest> variants;
}