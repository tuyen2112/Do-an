import jakarta.validation.constraints.AssertTrue;
package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO đại diện cho một mục trong đơn hàng (product hoặc combo).
 */
@Data
public class OrderItemRequest {
    /**
     * Đảm bảo phải có productId hoặc comboId (ít nhất một trường không null)
     */
    @AssertTrue(message = "Mỗi mục hàng phải có productId hoặc comboId")
    public boolean isValidItemType() {
        return productId != null || comboId != null;
    }
    /**
     * ID của sản phẩm. Sẽ là null nếu đây là combo.
     */
    private Integer productId;

    /**
     * ID của gói combo. Sẽ là null nếu đây là sản phẩm.
     */
    private Integer comboId;

    /**
     * ID của biến thể sản phẩm (ProductVariant). Sẽ là null nếu không có biến thể hoặc đây là combo.
     */
    private Integer variantId;

    /**
     * Giá đơn vị (unitPrice) của sản phẩm hoặc combo hoặc biến thể (optional)
     */
    private Integer unitPrice;

    /**
     * Số lượng của sản phẩm hoặc combo. Phải lớn hơn hoặc bằng 1.
     */
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}