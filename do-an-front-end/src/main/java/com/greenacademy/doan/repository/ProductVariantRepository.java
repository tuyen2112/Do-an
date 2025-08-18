package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM ProductVariant v WHERE v.id = :id")
    Optional<ProductVariant> findWithLockById(@Param("id") Integer id);

    void deleteByProduct_Id(Integer productId);

    @Modifying
    @Query(value = "DELETE FROM product_variants WHERE product_id = :productId", nativeQuery = true)
    void deleteAllByProductIdNative(@Param("productId") Integer productId);
} 