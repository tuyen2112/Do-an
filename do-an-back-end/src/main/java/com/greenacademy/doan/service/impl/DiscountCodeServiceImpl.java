package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.DiscountCode;
import com.greenacademy.doan.domain.Order;
import com.greenacademy.doan.domain.OrderDiscount;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.DiscountCodeRequest;
import com.greenacademy.doan.model.request.DiscountCodeCheckRequest;
import com.greenacademy.doan.model.response.DiscountCodeResponse;
import com.greenacademy.doan.model.response.DiscountCodeCheckResponse;
import com.greenacademy.doan.model.response.OrderResponse;
import com.greenacademy.doan.repository.DiscountCodeRepository;
import com.greenacademy.doan.repository.OrderDiscountRepository;
import com.greenacademy.doan.repository.OrderRepository;
import com.greenacademy.doan.service.DiscountCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DiscountCodeServiceImpl implements DiscountCodeService {

    private final DiscountCodeRepository discountCodeRepository;
    private final OrderRepository orderRepository;
    private final OrderDiscountRepository orderDiscountRepository;

    @Override
    @Transactional
    public OrderResponse applyDiscount(Integer orderId, String code) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        DiscountCode discount = discountCodeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Discount code '" + code + "' is invalid."));

        // Perform all validation checks
        validateDiscount(discount, order);

        // Calculate and apply discount with rounding mode
        BigDecimal discountAmount = order.getSubtotalAmount()
                .multiply(discount.getDiscountPercent())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP); // Làm tròn đến 2 chữ số thập phân
        order.setTotalAmount(order.getSubtotalAmount().subtract(discountAmount));

        // Update usage count
        discount.setUsedCount(discount.getUsedCount() + 1);
        discountCodeRepository.save(discount);

        // Record the discount application
        OrderDiscount orderDiscount = order.getOrderDiscount();
        if (orderDiscount == null) {
            orderDiscount = new OrderDiscount();
            orderDiscount.setOrder(order);
            order.setOrderDiscount(orderDiscount); // Liên kết OrderDiscount với Order
        }
        orderDiscount.setDiscountCode(discount);
        orderDiscount.setDiscountAmount(discountAmount);

        // Lưu OrderDiscount trước để đảm bảo ID được sinh
        orderDiscountRepository.save(orderDiscount);
        // Lưu Order để cập nhật totalAmount và mối quan hệ
        orderRepository.save(order);

        // Làm mới Order để tải OrderDiscount
        orderRepository.flush();
        Order updatedOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found after update"));

        // Kiểm tra xem OrderDiscount đã được tải chưa
        if (updatedOrder.getOrderDiscount() == null) {
            throw new IllegalStateException("OrderDiscount not associated with Order after save");
        }

        return OrderResponse.fromEntity(updatedOrder);
    }

    private void validateDiscount(DiscountCode discount, Order order) {
        if (order.getOrderDiscount() != null) {
            throw new IllegalStateException("This order has already been discounted.");
        }
        if (LocalDate.now().isBefore(discount.getStartDate()) || LocalDate.now().isAfter(discount.getEndDate())) {
            throw new IllegalStateException("Discount code is not active at this time.");
        }
        if (discount.getUsedCount() >= discount.getMaxUses()) {
            throw new IllegalStateException("Discount code has reached its usage limit.");
        }
        if (discount.getMinOrderAmount() != null && order.getSubtotalAmount().compareTo(discount.getMinOrderAmount()) < 0) {
            throw new IllegalStateException("Order does not meet the minimum amount for this discount.");
        }
    }

    // Các phương thức khác giữ nguyên
    @Override
    @Transactional(readOnly = true)
    public DiscountCodeCheckResponse checkDiscountCode(DiscountCodeCheckRequest request) {
        DiscountCode discount = discountCodeRepository.findByCode(request.getCode())
                .orElseThrow(() -> new ResourceNotFoundException("Discount code '" + request.getCode() + "' is invalid."));

        LocalDate now = LocalDate.now();
        if (discount.getStartDate() != null && now.isBefore(discount.getStartDate())) {
            throw new IllegalStateException("Discount code is not active yet.");
        }
        if (discount.getEndDate() != null && now.isAfter(discount.getEndDate())) {
            throw new IllegalStateException("Discount code has expired.");
        }
        if (discount.getUsedCount() >= discount.getMaxUses()) {
            throw new IllegalStateException("Discount code has reached its usage limit.");
        }
        if (discount.getMinOrderAmount() != null && request.getTotal() < discount.getMinOrderAmount().doubleValue()) {
            throw new IllegalStateException("Order does not meet the minimum amount for this discount.");
        }
        // Tính số tiền giảm
        double amount = 0;
        if (discount.getDiscountPercent() != null && request.getTotal() > 0) {
            amount = request.getTotal() * discount.getDiscountPercent().doubleValue() / 100.0;
        }
        DiscountCodeCheckResponse response = new DiscountCodeCheckResponse();
        response.setCode(discount.getCode());
        response.setDiscountPercent(discount.getDiscountPercent());
        response.setMinOrderAmount(discount.getMinOrderAmount());
        response.setEndDate(discount.getEndDate());
        response.setMaxUses(discount.getMaxUses());
        response.setUsedCount(discount.getUsedCount());
        response.setActive(true);
        response.setAmount(amount);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscountCodeResponse> getAllDiscountCodesForUser() {
        LocalDate now = LocalDate.now();
        return discountCodeRepository.findAll().stream()
                .filter(dc ->
                        (dc.getEndDate() == null || now.isBefore(dc.getEndDate()) || now.isEqual(dc.getEndDate())) &&
                                dc.getUsedCount() < dc.getMaxUses()
                )
                .map(DiscountCodeResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DiscountCodeResponse> getAllDiscountCodes(Pageable pageable) {
        return discountCodeRepository.findAll(pageable).map(DiscountCodeResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public DiscountCodeResponse getDiscountCodeById(Integer id) {
        return discountCodeRepository.findById(id)
                .map(DiscountCodeResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Discount Code not found with id: " + id));
    }

    @Override
    @Transactional
    public DiscountCodeResponse createDiscountCode(DiscountCodeRequest request) {
        if (discountCodeRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Discount code already exists.");
        }
        DiscountCode discountCode = new DiscountCode();
        mapDtoToEntity(request, discountCode);
        return DiscountCodeResponse.fromEntity(discountCodeRepository.save(discountCode));
    }

    @Override
    @Transactional
    public DiscountCodeResponse updateDiscountCode(Integer id, DiscountCodeRequest request) {
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Discount code not found with id: " + id));
        mapDtoToEntity(request, discountCode);
        return DiscountCodeResponse.fromEntity(discountCodeRepository.save(discountCode));
    }

    @Override
    @Transactional
    public void deleteDiscountCode(Integer id) {
        if (!discountCodeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Discount code not found with id: " + id);
        }
        discountCodeRepository.deleteById(id);
    }

    private void mapDtoToEntity(DiscountCodeRequest request, DiscountCode discountCode) {
        discountCode.setCode(request.getCode());
        discountCode.setDiscountPercent(request.getDiscountPercent());
        discountCode.setStartDate(request.getStartDate());
        discountCode.setEndDate(request.getEndDate());
        discountCode.setMaxUses(request.getMaxUses());
        discountCode.setMinOrderAmount(request.getMinOrderAmount());
    }
}