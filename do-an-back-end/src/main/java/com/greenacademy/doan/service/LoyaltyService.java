package com.greenacademy.doan.service;

import com.greenacademy.doan.domain.Order;
import com.greenacademy.doan.model.response.LoyaltyResponse;
import com.greenacademy.doan.model.response.LoyaltyTransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * Interface for services related to the Customer Loyalty Program.
 */
public interface LoyaltyService {

    /**
     * Calculates and adds loyalty points for a customer after an order is completed.
     * This method will also trigger a check to see if the customer's tier should be upgraded.
     *
     * @param order The completed Order entity.
     */
    void addPointsForOrder(Order order);

    /**
     * Get customer loyalty information
     */
    LoyaltyResponse getCustomerLoyalty(Integer profileId);

    /**
     * Get all loyalty transactions with filtering
     */
    Page<LoyaltyTransactionResponse> getTransactions(Pageable pageable, Integer customerId,
                                                     String transactionType, String from, String to);

    /**
     * Get transaction by ID
     */
    LoyaltyTransactionResponse getTransactionById(Long transactionId);

    /**
     * Add points to customer
     */
    LoyaltyTransactionResponse addPoints(Integer profileId, Integer points, String reason);

    /**
     * Deduct points from customer
     */
    LoyaltyTransactionResponse deductPoints(Integer profileId, Integer points, String reason);

    /**
     * Get loyalty statistics
     */
    Map<String, Object> getLoyaltyStats();

    /**
     * Get top customers by points
     */
    List<LoyaltyResponse> getTopCustomers(int limit);


}