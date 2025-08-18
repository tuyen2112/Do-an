package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO (Data Transfer Object) chứa thông tin để tạo hoặc cập nhật một Dịch vụ.
 */
@Data
public class ServiceRequest {

    /**
     * Tên của dịch vụ. Bắt buộc và không được để trống.
     */
    @NotBlank(message = "Service name is required")
    @Size(max = 100, message = "Service name must be less than 100 characters")
    private String serviceName;

    /**
     * Mô tả chi tiết về dịch vụ. Trường này không bắt buộc.
     */
    private String description;

    /**
     * Đường dẫn URL đến hình ảnh minh họa cho dịch vụ.
     */
    private String imageUrl;

    /**
     * Giá của dịch vụ. Bắt buộc và phải là một số dương.
     */
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    private BigDecimal price;

    /**
     * Thời gian thực hiện dịch vụ, tính bằng phút. Bắt buộc và phải lớn hơn 0.
     */
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer duration;

    @Size(max = 50)
    private String sku;
}