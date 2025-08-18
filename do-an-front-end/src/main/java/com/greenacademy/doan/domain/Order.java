package com.greenacademy.doan.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime; // Use LocalDateTime for more convenient handling
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Entity representing a customer's Order.
 * This is a central entity in the e-commerce flow.
 */
@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id", nullable = false)
    private Integer orderId; // FIX 1: Renamed 'id' to 'orderId' for clarity

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "subtotal_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotalAmount;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Lob
    @Column(name = "note")
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Column(name = "order_date", updatable = false)
    private LocalDateTime orderDate;

    // --- Enum definitions for statuses ---
    public enum OrderStatus {
        pending,
        completed,
        cancelled
    }
    public enum PaymentStatus {
        pending,
        completed
    }

    // --- Relationships ---

    @OneToMany(mappedBy = "order")
    private Set<LoyaltyTransaction> loyaltyTransactions = new LinkedHashSet<>();

    @OneToMany(mappedBy = "order")
    private Set<Notification> notifications = new LinkedHashSet<>();

    /**
     * FIX 3: Added cascade and orphanRemoval for better relationship management.
     * When an Order is saved, its discount record is also saved.
     * If a discount is removed from the order, the record is deleted.
     */
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private OrderDiscount orderDiscount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OrderItem> orderItems = new LinkedHashSet<>();

    /**
     * FIX 4: Use JPA Lifecycle Callback to set the timestamp in the application.
     */
    @PrePersist
    protected void onCreate() {
        orderDate = LocalDateTime.now();
        // Set default statuses when a new order is created
        if (status == null) {
            status = OrderStatus.pending;
        }
        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.pending;
        }
    }
}