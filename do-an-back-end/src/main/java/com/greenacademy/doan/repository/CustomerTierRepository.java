package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.CustomerTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for the {@link CustomerTier} entity.
 * Provides CRUD operations and custom finders for managing customer loyalty tiers.
 */
@Repository
public interface CustomerTierRepository extends JpaRepository<CustomerTier, Integer> {

    /**
     * Finds the highest customer tier that a user is eligible for based on their points.
     * This is a derived query method; Spring Data JPA automatically creates the implementation.
     *
     * How it works:
     * 1. It finds all tiers where `minPoints` is less than or equal to the user's current points.
     * 2. It sorts these eligible tiers by `minPoints` in descending order (e.g., Gold, then Silver, then Bronze).
     * 3. It takes the `First` (or top) result, which will be the highest possible tier.
     *
     * @param points The total points of the customer.
     * @return An Optional containing the highest eligible CustomerTier.
     */
    Optional<CustomerTier> findFirstByMinPointsLessThanEqualOrderByMinPointsDesc(int points);
}