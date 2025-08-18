package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.ApplyDiscountRequest;
import com.greenacademy.doan.model.request.OrderRequest;
import com.greenacademy.doan.model.response.OrderResponse;
import com.greenacademy.doan.service.DiscountCodeService;
import com.greenacademy.doan.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Controller chịu trách nhiệm xử lý các request liên quan đến Đơn hàng (Order).
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final DiscountCodeService discountCodeService; // SỬA LỖI 2: Chỉ inject service cần thiết

    /**
     * Tạo một đơn hàng mới (hoặc thêm item vào giỏ hàng).
     * Người dùng có thể thêm Product, Service, hoặc Combo vào đây.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('user')")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse newOrderResponse = orderService.createOrder(request);
        return new ResponseEntity<>(newOrderResponse, HttpStatus.CREATED);
    }

    /**
     * Lấy chi tiết một đơn hàng theo ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Integer id, Principal principal) {
        return ResponseEntity.ok(orderService.getOrderById(id, principal));
    }

    /**
     * Lấy danh sách đơn hàng của người dùng đang đăng nhập.
     */
    @GetMapping("/my-orders")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<OrderResponse>> getMyOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getMyOrders(pageable));
    }

    /**
     * Hoàn tất một đơn hàng.
     */
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('user')")
    public ResponseEntity<OrderResponse> completeOrder(@PathVariable Integer id) {
        return ResponseEntity.ok(orderService.completeOrder(id));
    }

    /**
     * Hủy một đơn hàng.
     */
    @PutMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Integer id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    // =============== ÁP DỤNG MÃ GIẢM GIÁ ===============

    /**
     * SỬA LỖI 3: Loại bỏ hoàn toàn endpoint `/apply-combo`.
     * Logic mua combo đã được xử lý trong `createOrder`.
     */

    /**
     * Áp dụng mã giảm giá THƯỜNG cho một đơn hàng.
     */
    @PostMapping("/{orderId}/apply-discount")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponse> applyDiscount(
            @PathVariable Integer orderId,
            @Valid @RequestBody ApplyDiscountRequest request
    ) {
        // Gọi đến DiscountService thay vì một service không tồn tại
        OrderResponse updatedOrder = discountCodeService.applyDiscount(orderId, request.getCode());
        return ResponseEntity.ok(updatedOrder);
    }

    /**
     * Lấy danh sách tất cả đơn hàng (chỉ cho admin).
     */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<OrderResponse>> getAllOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }
}