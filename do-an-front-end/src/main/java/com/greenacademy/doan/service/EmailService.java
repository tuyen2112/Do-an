package com.greenacademy.doan.service;

import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.model.response.EmailLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface EmailService {
    // Gửi email
    void sendHtmlEmail(Profile recipientProfile, String subject, String htmlContent);

    // Đọc log
    Page<EmailLogResponse> getAllEmailLogs(Pageable pageable);
    Page<EmailLogResponse> getAllEmailLogs(Pageable pageable, String recipient, String status);
    Page<EmailLogResponse> getEmailLogsByRecipient(String email, Pageable pageable);
    EmailLogResponse getEmailLogById(Long id);
    List<EmailLogResponse> getRecentEmailLogs(int limit);
    Map<String, Object> getEmailStats();
    
    // Quản lý log
    void deleteEmailLog(Long id);
    int cleanupOldEmailLogs(int daysOld);
    
    // Cấu hình email
    Map<String, String> getEmailConfig();
}