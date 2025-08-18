package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.AuditLog;
import com.greenacademy.doan.model.response.AuditLogResponse;
import com.greenacademy.doan.repository.AuditLogRepository;
import com.greenacademy.doan.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Implementation of services related to reading Audit Logs.
 * Writing logs is handled automatically by an external mechanism like AuditLogListener.
 */
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogs(Pageable pageable, String username, String action, String entityType, String from, String to) {
        try {
            // Xử lý lọc theo các tham số
            if (username != null && !username.isEmpty() && action != null && !action.isEmpty() && entityType != null && !entityType.isEmpty() && from != null && to != null) {
                Instant fromDate = LocalDate.parse(from).atStartOfDay().toInstant(ZoneOffset.UTC);
                Instant toDate = LocalDate.parse(to).atTime(23, 59, 59).toInstant(ZoneOffset.UTC);
                return auditLogRepository
                        .findByProfile_UsernameContainingAndActionContainingAndTableNameContainingAndCreatedAtBetween(
                                username, action, entityType, fromDate, toDate, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (username != null && !username.isEmpty() && action != null && !action.isEmpty() && entityType != null && !entityType.isEmpty()) {
                return auditLogRepository
                        .findByProfile_UsernameContainingAndActionContainingAndTableNameContaining(username, action, entityType, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (username != null && !username.isEmpty() && action != null && !action.isEmpty() && from != null && to != null) {
                Instant fromDate = LocalDate.parse(from).atStartOfDay().toInstant(ZoneOffset.UTC);
                Instant toDate = LocalDate.parse(to).atTime(23, 59, 59).toInstant(ZoneOffset.UTC);
                return auditLogRepository
                        .findByProfile_UsernameContainingAndActionContainingAndCreatedAtBetween(
                                username, action, fromDate, toDate, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (username != null && !username.isEmpty() && action != null && !action.isEmpty()) {
                return auditLogRepository
                        .findByProfile_UsernameContainingAndActionContaining(username, action, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (username != null && !username.isEmpty() && entityType != null && !entityType.isEmpty()) {
                return auditLogRepository
                        .findByProfile_UsernameContainingAndTableNameContaining(username, entityType, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (action != null && !action.isEmpty() && entityType != null && !entityType.isEmpty()) {
                return auditLogRepository
                        .findByActionContainingAndTableNameContaining(action, entityType, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (username != null && !username.isEmpty()) {
                return auditLogRepository
                        .findByProfile_UsernameContaining(username, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (action != null && !action.isEmpty()) {
                return auditLogRepository
                        .findByActionContaining(action, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (entityType != null && !entityType.isEmpty()) {
                return auditLogRepository
                        .findByTableNameContaining(entityType, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else if (from != null && to != null) {
                Instant fromDate = LocalDate.parse(from).atStartOfDay().toInstant(ZoneOffset.UTC);
                Instant toDate = LocalDate.parse(to).atTime(23, 59, 59).toInstant(ZoneOffset.UTC);
                return auditLogRepository
                        .findByCreatedAtBetween(fromDate, toDate, pageable)
                        .map(AuditLogResponse::fromEntity);
            } else {
                return auditLogRepository.findAll(pageable).map(AuditLogResponse::fromEntity);
            }
        } catch (Exception e) {
            // Log lỗi và trả về tất cả logs nếu có lỗi
            System.err.println("Error in getAuditLogs: " + e.getMessage());
            e.printStackTrace();
            return auditLogRepository.findAll(pageable).map(AuditLogResponse::fromEntity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponse getAuditLogById(Long id) {
        AuditLog log = auditLogRepository.findById(id.intValue())
                .orElseThrow(() -> new RuntimeException("Audit log not found"));
        return AuditLogResponse.fromEntity(log);
    }

    @Override
    @Transactional
    public int cleanupOldAuditLogs(int daysOld) {
        Instant before = Instant.now().minusSeconds(daysOld * 24L * 3600L);
        return (int) auditLogRepository.deleteByCreatedAtBefore(before);
    }
}