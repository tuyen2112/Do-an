package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.DiscountCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for the {@link DiscountCode} entity.
 * Provides CRUD operations and custom finders for discount codes.
 */
@Repository
public interface DiscountCodeRepository extends JpaRepository<DiscountCode, Integer> {

    /**
     * Finds a discount code by its unique code string.
     * Spring Data JPA automatically generates the query from this method name.
     *
     * @param code The code string to search for (e.g., "WELCOME10").
     * @return An Optional containing the DiscountCode if found.
     */
    Optional<DiscountCode> findByCode(String code);

    /**
     * Checks if a discount code with the given code string exists.
     * This is more efficient than findByCode if you only need to check for existence.
     *
     * @param code The code string to check.
     * @return true if a code exists, false otherwise.
     */
    boolean existsByCode(String code);
}