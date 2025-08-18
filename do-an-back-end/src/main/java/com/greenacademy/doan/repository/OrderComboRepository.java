package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.ComboItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderComboRepository extends JpaRepository<ComboItem, Integer> {
    // For now, the basic CRUD methods provided by JpaRepository are sufficient.
    // Custom query methods can be added here later if needed.
}