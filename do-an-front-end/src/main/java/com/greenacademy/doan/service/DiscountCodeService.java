package com.greenacademy.doan.service;
import java.util.List;

import com.greenacademy.doan.model.request.DiscountCodeRequest;
import com.greenacademy.doan.model.request.DiscountCodeCheckRequest;
import com.greenacademy.doan.model.response.DiscountCodeResponse;
import com.greenacademy.doan.model.response.DiscountCodeCheckResponse;
import com.greenacademy.doan.model.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface defining services for managing and applying Discount Codes.
 */
public interface DiscountCodeService {

    /**
     * [USER] Lấy danh sách mã giảm giá còn hạn, còn lượt sử dụng, đang hoạt động
     */
    List<DiscountCodeResponse> getAllDiscountCodesForUser();

    /**
     * [ADMIN] Gets a paginated list of all discount codes.
     */
    Page<DiscountCodeResponse> getAllDiscountCodes(Pageable pageable);

    /**
     * [ADMIN] Gets the details of a single discount code by its ID.
     */
    DiscountCodeResponse getDiscountCodeById(Integer id);

    /**
     * [ADMIN] Creates a new discount code.
     */
    DiscountCodeResponse createDiscountCode(DiscountCodeRequest request);

    /**
     * [ADMIN] Updates an existing discount code.
     */
    DiscountCodeResponse updateDiscountCode(Integer id, DiscountCodeRequest request);

    /**
     * [ADMIN] Deletes a discount code.
     */
    void deleteDiscountCode(Integer id);

    /**
     * Kiểm tra mã giảm giá cho đơn hàng
     */
    DiscountCodeCheckResponse checkDiscountCode(DiscountCodeCheckRequest request);

    /**
     * Áp dụng mã giảm giá cho đơn hàng (theo orderId và code)
     */
    OrderResponse applyDiscount(Integer orderId, String code);
}