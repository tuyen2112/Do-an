package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {

    Page<AuditLog> findByProfile_UsernameContainingAndActionContainingAndTableNameContainingAndCreatedAtBetween(
            String username, String action, String tableName, java.time.Instant from, java.time.Instant to, Pageable pageable);

    Page<AuditLog> findByProfile_UsernameContainingAndActionContainingAndTableNameContaining(
            String username, String action, String tableName, Pageable pageable);

    Page<AuditLog> findByProfile_UsernameContainingAndActionContainingAndCreatedAtBetween(
            String username, String action, java.time.Instant from, java.time.Instant to, Pageable pageable);

    Page<AuditLog> findByProfile_UsernameContainingAndActionContaining(
            String username, String action, Pageable pageable);

    Page<AuditLog> findByProfile_UsernameContainingAndTableNameContaining(
            String username, String tableName, Pageable pageable);

    Page<AuditLog> findByActionContainingAndTableNameContaining(
            String action, String tableName, Pageable pageable);

    Page<AuditLog> findByProfile_UsernameContaining(String username, Pageable pageable);

    Page<AuditLog> findByActionContaining(String action, Pageable pageable);

    Page<AuditLog> findByTableNameContaining(String tableName, Pageable pageable);

    Page<AuditLog> findByCreatedAtBetween(java.time.Instant from, java.time.Instant to, Pageable pageable);

    long deleteByCreatedAtBefore(java.time.Instant before);

}