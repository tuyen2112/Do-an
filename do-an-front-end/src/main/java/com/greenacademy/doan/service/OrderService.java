package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.OrderRequest;
import com.greenacademy.doan.model.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.security.Principal;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    OrderResponse getOrderById(Integer id, Principal principal);
    Page<OrderResponse> getAllOrders(Pageable pageable);
    Page<OrderResponse> getMyOrders(Pageable pageable);
    OrderResponse cancelOrder(Integer id);
    OrderResponse completeOrder(Integer orderId);
}