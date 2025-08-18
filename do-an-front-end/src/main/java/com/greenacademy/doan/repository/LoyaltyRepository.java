package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Loyalty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoyaltyRepository extends JpaRepository<Loyalty, Integer> {
    Optional<Loyalty> findByCustomer_Id(Integer customerId);
    
    // Get top customers by points
    List<Loyalty> findTop10ByOrderByPointsDesc();
    
    // Get top customers by points with custom limit
    @Query("SELECT l FROM Loyalty l ORDER BY l.points DESC")
    List<Loyalty> findTopByOrderByPointsDesc(Pageable pageable);
    
    // Native query to get top customers with profile and tier info
    @Query(value = "SELECT l.* FROM loyalty l " +
                   "JOIN customers c ON l.customer_id = c.customer_id " +
                   "JOIN profiles p ON c.profile_id = p.profile_id " +
                   "LEFT JOIN customer_tiers ct ON c.tier_id = ct.tier_id " +
                   "ORDER BY l.points DESC " +
                   "LIMIT :limit", nativeQuery = true)
    List<Loyalty> findTopCustomersNative(@Param("limit") int limit);
}