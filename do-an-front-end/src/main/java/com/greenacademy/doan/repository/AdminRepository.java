package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Integer> {
    Optional<Admin> findByProfile_Id(Integer profileId);
} 