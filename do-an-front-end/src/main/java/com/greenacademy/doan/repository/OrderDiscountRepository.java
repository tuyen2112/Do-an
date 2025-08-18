package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.OrderDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for the {@link OrderDiscount} entity.
 * This provides methods to interact with the 'order_discounts' table.
 */
@Repository
public interface OrderDiscountRepository extends JpaRepository<OrderDiscount, Integer> {

    /**
     * Checks if a discount has already been applied to a specific order.
     * This is very useful for preventing multiple discounts on a single order.
     *
     * @param orderId The ID of the order to check.
     * @return true if a discount record exists for the order, false otherwise.
     */
    boolean existsByOrder_OrderId(Integer orderId);

    /**
     * Finds the specific discount application record for a given order.
     *
     * @param orderId The ID of the order.
     * @return An Optional containing the OrderDiscount record if it exists.
     */
    Optional<OrderDiscount> findByOrder_OrderId(Integer orderId);
}