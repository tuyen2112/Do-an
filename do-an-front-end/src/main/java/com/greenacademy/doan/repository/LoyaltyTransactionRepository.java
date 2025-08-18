package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.LoyaltyTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, Integer> {
    
    // Find transactions by customer
    Page<LoyaltyTransaction> findByLoyalty_Customer_IdOrderByTransactionDateDesc(
            Integer customerId, Pageable pageable);
    
    // Find transactions by date range
    Page<LoyaltyTransaction> findByTransactionDateBetweenOrderByTransactionDateDesc(
            Instant from, Instant to, Pageable pageable);
    
    // Find transactions by customer and date range
    Page<LoyaltyTransaction> findByLoyalty_Customer_IdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Integer customerId, Instant from, Instant to, Pageable pageable);
    
    // Get all transactions ordered by date
    Page<LoyaltyTransaction> findAllByOrderByTransactionDateDesc(Pageable pageable);
    
    // Count transactions by customer
    long countByLoyalty_Customer_Id(Integer customerId);
} 