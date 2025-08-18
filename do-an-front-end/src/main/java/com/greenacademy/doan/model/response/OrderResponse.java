package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Order;
import com.greenacademy.doan.domain.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO (Data Transfer Object) chứa thông tin chi tiết và đầy đủ của một Đơn hàng
 * để trả về cho client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class OrderResponse {

    private Integer orderId;
    private LocalDateTime orderDate;
    private String status;
    private String paymentStatus;
    private BigDecimal subtotalAmount;
    private BigDecimal totalAmount;
    private String note;
    private CustomerInfo customer;
    private List<OrderItemResponse> items;
    private String discountCode; // Mã giảm giá đã áp dụng

    /**
     * Phương thức tĩnh (factory method) để chuyển đổi từ Order Entity sang OrderResponse DTO.
     * @param order Đối tượng Order Entity từ database.
     * @return Một đối tượng OrderResponse đã được điền đầy đủ thông tin.
     */
    public static OrderResponse fromEntity(Order order) {
        // Chuyển đổi danh sách OrderItem entity sang danh sách OrderItemResponse DTO
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(OrderItemResponse::fromEntity)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus().name())
                .paymentStatus(order.getPaymentStatus().name())
                .subtotalAmount(order.getSubtotalAmount())
                .totalAmount(order.getTotalAmount())
                .note(order.getNote())
                .customer(CustomerInfo.fromEntity(order.getCustomer()))
                .items(itemResponses)
                .discountCode(order.getOrderDiscount() != null ? order.getOrderDiscount().getDiscountCode().getCode() : null)
                .build();
    }

    /**
     * DTO lồng nhau chứa thông tin cơ bản của khách hàng.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerInfo {
        private Integer customerId;
        private String fullName;
        private String email;
        private String phone;

        public static CustomerInfo fromEntity(com.greenacademy.doan.domain.Customer customer) {
            return CustomerInfo.builder()
                    .customerId(customer.getId())
                    .fullName(customer.getProfile().getFullName())
                    .email(customer.getProfile().getEmail())
                    .phone(customer.getProfile().getPhone())
                    .build();
        }
    }

    /**
     * DTO lồng nhau chứa thông tin chi tiết của một mục trong đơn hàng.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private Integer orderItemId;
        private Integer productId;
        private String productName;
        private Integer variantId;
        private String variantColor;
        private String variantImageUrl;
        private Integer serviceId;
        private String serviceName;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal itemTotal;

        public static OrderItemResponse fromEntity(OrderItem orderItem) {
            BigDecimal itemTotal = orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

            OrderItemResponseBuilder builder = OrderItemResponse.builder()
                    .orderItemId(orderItem.getId())
                    .quantity(orderItem.getQuantity())
                    .unitPrice(orderItem.getUnitPrice())
                    .itemTotal(itemTotal);

            if (orderItem.getProduct() != null) {
                builder.productId(orderItem.getProduct().getId())
                        .productName(orderItem.getProduct().getProductName());
                
                // Thêm thông tin variant nếu có
                if (orderItem.getProductVariant() != null) {
                    builder.variantId(orderItem.getProductVariant().getId())
                            .variantColor(orderItem.getProductVariant().getColor())
                            .variantImageUrl(orderItem.getProductVariant().getImageUrl());
                }
            } else if (orderItem.getService() != null) {
                builder.serviceId(orderItem.getService().getId())
                        .serviceName(orderItem.getService().getServiceName());
            }

            return builder.build();
        }
    }
}