package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.DiscountCodeRequest;
import java.util.List;
import com.greenacademy.doan.model.request.DiscountCodeCheckRequest;
import com.greenacademy.doan.model.response.DiscountCodeResponse;
import com.greenacademy.doan.model.response.DiscountCodeCheckResponse;
import com.greenacademy.doan.service.DiscountCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller specifically for managing Discount Codes.
 * Requires 'admin' authority for all endpoints.
 */
@RestController
@RequestMapping("/api/discounts")
@RequiredArgsConstructor
public class DiscountCodeController {

    private final DiscountCodeService discountCodeService;

    /**
     * Get all active/available discount codes for users (còn hạn, còn lượt, đang hoạt động)
     * GET /api/discounts/active
     */
    @GetMapping("/active")
    public ResponseEntity<List<DiscountCodeResponse>> getActiveDiscountCodes() {
        List<DiscountCodeResponse> activeCodes = discountCodeService.getAllDiscountCodesForUser();
        return ResponseEntity.ok(activeCodes);
    }

    /**
     * Kiểm tra mã giảm giá cho đơn hàng
     * POST /api/discounts/check
     */
    @PostMapping("/check")
    public ResponseEntity<DiscountCodeCheckResponse> checkDiscountCode(@RequestBody DiscountCodeCheckRequest request) {
        DiscountCodeCheckResponse result = discountCodeService.checkDiscountCode(request);
        return ResponseEntity.ok(result);
    }

    /**
     * Get a paginated list of all discount codes.
     * GET /api/admin/discounts
     */
    @GetMapping
    public ResponseEntity<Page<DiscountCodeResponse>> getAllDiscountCodes(Pageable pageable) {
        return ResponseEntity.ok(discountCodeService.getAllDiscountCodes(pageable));
    }

    /**
     * Get the details of a single discount code by its ID.
     * GET /api/admin/discounts/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<DiscountCodeResponse> getDiscountCodeById(@PathVariable Integer id) {
        return ResponseEntity.ok(discountCodeService.getDiscountCodeById(id));
    }

    /**
     * Create a new discount code.
     * POST /api/admin/discounts
     */
    @PostMapping
    public ResponseEntity<DiscountCodeResponse> createDiscountCode(@Valid @RequestBody DiscountCodeRequest request) {
        return new ResponseEntity<>(discountCodeService.createDiscountCode(request), HttpStatus.CREATED);
    }

    /**
     * Update an existing discount code.
     * PUT /api/admin/discounts/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<DiscountCodeResponse> updateDiscountCode(@PathVariable Integer id, @Valid @RequestBody DiscountCodeRequest request) {
        return ResponseEntity.ok(discountCodeService.updateDiscountCode(id, request));
    }

    /**
     * Delete a discount code.
     * DELETE /api/admin/discounts/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiscountCode(@PathVariable Integer id) {
        discountCodeService.deleteDiscountCode(id);
        return ResponseEntity.noContent().build(); // Returns 204 No Content on successful deletion
    }
}