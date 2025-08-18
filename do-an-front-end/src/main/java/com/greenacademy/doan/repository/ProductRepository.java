package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for the {@link Product} entity.
 * Provides full CRUD, pagination, and custom finder methods for products.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    // Tìm kiếm sản phẩm chỉ theo tên (case-insensitive, partial match)

    /**
     * Finds a paginated list of products whose names contain the given search term, ignoring case.
     * This is useful for implementing a product search bar.
     *
     * @param name The search term.
     * @param pageable Pagination information.
     * @return A page of matching products.
     */
    Page<Product> findByProductNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * Finds a paginated list of active products belonging to a specific category.
     * This is useful for creating category filter pages for customers.
     *
     * @param category The category to filter by.
     * @param pageable Pagination information.
     * @return A page of matching active products.
     */
    Page<Product> findByCategoryAndIsActiveTrue(String category, Pageable pageable);

    /**
     * Finds a product by its ID and applies a pessimistic write lock on the database row.
     * This is a CRITICAL method for safely handling inventory updates in a multi-user environment.
     * When a transaction calls this method, it locks the product row, forcing other transactions
     * that want to access the same row to wait, thus preventing race conditions.
     *
     * @param productId The ID of the product to find and lock.
     * @return An Optional containing the locked product.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Product> findWithLockById(Integer productId);

    Page<Product> findByIsActiveTrue(Pageable pageable);

    /**
     * Finds all products with pagination (for admin use).
     * This method returns all products regardless of their active status.
     *
     * @param pageable Pagination information.
     * @return A page of all products.
     */
    Page<Product> findAll(Pageable pageable);
}