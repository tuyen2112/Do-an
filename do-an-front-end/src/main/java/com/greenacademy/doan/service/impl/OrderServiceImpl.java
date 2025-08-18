package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.*;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.OrderRequest;
import com.greenacademy.doan.model.response.OrderResponse;
import com.greenacademy.doan.repository.*;
import com.greenacademy.doan.service.LoyaltyService;
import com.greenacademy.doan.service.NotificationService;
import com.greenacademy.doan.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ServiceRepository serviceRepository;
    private final ComboRepository comboRepository;
    private final CustomerRepository customerRepository;
    private final LoyaltyService loyaltyService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepository.findByProfileUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found for username: " + username));

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setNote(request.getNote());

        Set<OrderItem> orderItems = new HashSet<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (var itemRequest : request.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setQuantity(itemRequest.getQuantity());

            if (itemRequest.getProductId() != null) {
                Product product = productRepository.findById(itemRequest.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
                orderItem.setProduct(product);
                
                // Ưu tiên unitPrice từ frontend, fallback về database nếu không có
                BigDecimal unitPrice = null;
                if (itemRequest.getUnitPrice() != null && itemRequest.getUnitPrice() > 0) {
                    unitPrice = new BigDecimal(itemRequest.getUnitPrice());
                } else {
                    unitPrice = product.getPrice();
                }
                orderItem.setUnitPrice(unitPrice);
                
                // Nếu có variantId, set productVariant
                if (itemRequest.getVariantId() != null) {
                    ProductVariant variant = productVariantRepository.findById(itemRequest.getVariantId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));
                    orderItem.setProductVariant(variant);
                    
                    // Nếu variant có giá riêng, ưu tiên variant price
                    if (variant.getPrice() != null && (itemRequest.getUnitPrice() == null || itemRequest.getUnitPrice() == 0)) {
                        orderItem.setUnitPrice(variant.getPrice());
                    }
                }
            } else if (itemRequest.getServiceId() != null) {
                com.greenacademy.doan.domain.Service service = serviceRepository.findById(itemRequest.getServiceId())
                        .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
                orderItem.setService(service);
                orderItem.setUnitPrice(service.getPrice());
            } else if (itemRequest.getComboId() != null) {
                Combo combo = comboRepository.findById(itemRequest.getComboId())
                        .orElseThrow(() -> new ResourceNotFoundException("Combo not found"));
                orderItem.setCombo(combo);
                orderItem.setUnitPrice(combo.getPrice());
            } else {
                continue;
            }

            orderItem.setOrder(order);
            orderItems.add(orderItem);
            subtotal = subtotal.add(orderItem.getUnitPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }
        if (orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        order.setOrderItems(orderItems);
        // Lấy discount từ OrderDiscount nếu có
        BigDecimal discount = BigDecimal.ZERO;
        if (order.getOrderDiscount() != null && order.getOrderDiscount().getAmount() != null) {
            discount = order.getOrderDiscount().getAmount();
        }
        BigDecimal total = subtotal.subtract(discount);
        order.setSubtotalAmount(subtotal);
        order.setTotalAmount(total);
        order.setStatus(Order.OrderStatus.pending);
        order.setPaymentStatus(Order.PaymentStatus.pending);

        Order savedOrder = orderRepository.save(order);
        return OrderResponse.fromEntity(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Integer id, Principal principal) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        Profile currentUser = (Profile) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (!order.getCustomer().getProfile().getUsername().equals(currentUser.getUsername()) &&
                !currentUser.getRole().equals(Profile.Role.admin)) {
            throw new AccessDeniedException("You do not have permission to view this order.");
        }

        return OrderResponse.fromEntity(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(OrderResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return orderRepository.findByCustomerProfileUsernameOrderByOrderDateDesc(username, pageable)
                .map(OrderResponse::fromEntity);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Integer id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        if (order.getStatus() != Order.OrderStatus.pending) {
            throw new IllegalStateException("Only pending orders can be cancelled.");
        }

        order.setStatus(Order.OrderStatus.cancelled);

        // Hoàn trả tồn kho cho các sản phẩm trong đơn
        for (OrderItem item : order.getOrderItems()) {
            if (item.getProductVariant() != null) {
                // Hoàn trả tồn kho cho ProductVariant
                ProductVariant variant = item.getProductVariant();
                variant.setStock(variant.getStock() + item.getQuantity());
                productVariantRepository.save(variant);
            } else if (item.getProduct() != null) {
                // Không có variant thì không thể hoàn trả tồn kho
                // Vì Product không còn có trường stock nữa
                // Có thể log warning hoặc throw exception tùy theo business logic
                System.out.println("Warning: Cannot restock product without variant: " + item.getProduct().getProductName());
            } else if (item.getCombo() != null) {
                // Hoàn trả tồn kho cho các sản phẩm bên trong combo
                for (ComboItem comboItem : item.getCombo().getItems()) {
                    if (comboItem.getProduct() != null) {
                        Product underlyingProduct = comboItem.getProduct();
                        int totalToRestock = comboItem.getQuantity() * item.getQuantity();
                        
                        // Hoàn trả stock vào variant đầu tiên (có thể cải thiện logic này)
                        if (underlyingProduct.getVariants() != null && !underlyingProduct.getVariants().isEmpty()) {
                            ProductVariant firstVariant = underlyingProduct.getVariants().iterator().next();
                            firstVariant.setStock(firstVariant.getStock() + totalToRestock);
                            productVariantRepository.save(firstVariant);
                        }
                    }
                }
            }
        }

        Order cancelledOrder = orderRepository.save(order);
        notificationService.createOrderCancellationNotification(cancelledOrder);
        return OrderResponse.fromEntity(cancelledOrder);
    }

    @Override
    @Transactional
    public OrderResponse completeOrder(Integer orderId) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

            if (order.getStatus() == Order.OrderStatus.completed) {
                throw new IllegalStateException("Order is already completed.");
            }

            // Kiểm tra và trừ kho
            for (OrderItem item : order.getOrderItems()) {
                if (item.getProductVariant() != null) {
                    // Xử lý tồn kho ở cấp độ ProductVariant
                    ProductVariant variant = productVariantRepository.findWithLockById(item.getProductVariant().getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));

                    if (variant.getStock() < item.getQuantity()) {
                        throw new IllegalStateException("Not enough stock for variant: " + variant.getColor() + " of product: " + variant.getProduct().getProductName());
                    }
                    variant.setStock(variant.getStock() - item.getQuantity());
                    productVariantRepository.save(variant);

                } else if (item.getProduct() != null) {
                    // Không có variant thì không thể xử lý tồn kho
                    // Vì Product không còn có trường stock nữa
                    throw new IllegalStateException("Product must have variants to manage stock: " + item.getProduct().getProductName());

                } else if (item.getCombo() != null) {
                    for (ComboItem comboItem : item.getCombo().getItems()) {
                        if (comboItem.getProduct() != null) {
                            // Xử lý product trong combo (chưa hỗ trợ variant trong combo)
                            // Vì Product không còn có trường stock, cần xử lý qua variants
                            Product underlyingProduct = productRepository.findWithLockById(comboItem.getProduct().getId())
                                    .orElseThrow(() -> new ResourceNotFoundException("Product in combo not found"));

                            // Kiểm tra tổng stock từ tất cả variants
                            int totalAvailableStock = 0;
                            if (underlyingProduct.getVariants() != null) {
                                totalAvailableStock = underlyingProduct.getVariants().stream()
                                        .mapToInt(ProductVariant::getStock)
                                        .sum();
                            }

                            int totalToDecrement = comboItem.getQuantity() * item.getQuantity();
                            if (totalAvailableStock < totalToDecrement) {
                                throw new IllegalStateException("Not enough stock for product in combo: " + underlyingProduct.getProductName());
                            }

                            // Trừ stock từ variant đầu tiên (có thể cải thiện logic này)
                            if (underlyingProduct.getVariants() != null && !underlyingProduct.getVariants().isEmpty()) {
                                ProductVariant firstVariant = underlyingProduct.getVariants().iterator().next();
                                int stockToDecrement = Math.min(firstVariant.getStock(), totalToDecrement);
                                firstVariant.setStock(firstVariant.getStock() - stockToDecrement);
                                productVariantRepository.save(firstVariant);
                            }
                        }
                    }
                }
            }

            // Cập nhật trạng thái đơn hàng
            order.setStatus(Order.OrderStatus.completed);
            order.setPaymentStatus(Order.PaymentStatus.completed);

            Order savedOrder = orderRepository.save(order);

            // Gọi các service khác để xử lý nghiệp vụ liên quan
            loyaltyService.addPointsForOrder(savedOrder);
            notificationService.createOrderCompletionNotification(savedOrder);

            return OrderResponse.fromEntity(savedOrder);

        } catch (DataAccessException e) {
            throw new IllegalStateException("Could not complete order due to a data conflict or database issue. Please try again.", e);
        }
    }
}
