package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for the {@link Staff} entity.
 * By extending JpaRepository, it inherits full CRUD and pagination capabilities.
 */
@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {
    // FIX: Changed from CrudRepository to JpaRepository to support pagination.

    // Spring Data JPA will automatically provide implementations for standard methods.
    // You can add custom query methods here if needed in the future.
    // Example:
    // Optional<Staff> findByProfile_Email(String email);
    // Tìm staff theo profile id
    java.util.Optional<Staff> findByProfile_Id(Integer profileId);
}