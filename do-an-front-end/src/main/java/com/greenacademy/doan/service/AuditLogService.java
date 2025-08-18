package com.greenacademy.doan.service;

import com.greenacademy.doan.model.response.AuditLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface defining services for READING audit logs.
 * The writing of logs is handled automatically by AuditLogListener.
 */
public interface AuditLogService {

    /**
     * Lấy danh sách log, có thể lọc theo username, action, entityType, thời gian.
     */
    Page<AuditLogResponse> getAuditLogs(Pageable pageable, String username, String action, String entityType, String from, String to);

    /**
     * Lấy chi tiết log theo id
     */
    AuditLogResponse getAuditLogById(Long id);

    /**
     * Xóa log cũ hơn N ngày
     */
    int cleanupOldAuditLogs(int daysOld);
}