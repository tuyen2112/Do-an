package com.greenacademy.doan.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

/**
 * DTO (Data Transfer Object) chứa thông tin để tạo một đơn hàng mới.
 * Đây là đối tượng mà client (frontend) sẽ gửi lên trong body của request.
 */
@Data
public class OrderRequest {

    /**
     * Danh sách các mục (sản phẩm hoặc combo) trong đơn hàng.
     * Danh sách này không được trống và mỗi mục trong đó sẽ được kiểm tra tính hợp lệ.
     */
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderItemRequest> items;

    /**
     * Ghi chú cho đơn hàng (optional)
     */
    private String note;

    /**
     * Mã giảm giá áp dụng cho đơn hàng (nếu có)
     */
    private String discountCode;

    /**
     * Số tiền giảm giá (nếu có)
     */
    private Integer discountAmount;

    // ...OrderRequest chỉ chứa thông tin đơn hàng, không chứa OrderItemRequest lồng nhau...
}