package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.EmailLog;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.repository.EmailLogRepository;
import com.greenacademy.doan.service.EmailService;
import com.greenacademy.doan.model.response.EmailLogResponse;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    @Async
    public void sendHtmlEmail(Profile recipientProfile, String subject, String htmlContent) {
        String recipientEmailAddress = recipientProfile.getEmail();
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "utf-8");
            helper.setFrom(fromEmail);
            helper.setTo(recipientEmailAddress);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            logEmail(recipientEmailAddress, subject, htmlContent, EmailLog.EmailStatus.sent);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", recipientEmailAddress, e.getMessage());
            logEmail(recipientEmailAddress, subject, htmlContent, EmailLog.EmailStatus.failed);
        }
    }

    private void logEmail(String recipientEmail, String subject, String body, EmailLog.EmailStatus status) {
        EmailLog emailLog = new EmailLog();
        // SỬA LẠI LOGIC: Gọi đúng các setter của entity bạn cung cấp
        emailLog.setRecipientEmail(recipientEmail);
        emailLog.setSubject(subject);
        emailLog.setBody(body);
        emailLog.setStatus(status);
        emailLogRepository.save(emailLog);
    }

    // Các phương thức đọc log
    @Override
    @Transactional(readOnly = true)
    public Page<EmailLogResponse> getAllEmailLogs(Pageable pageable) {
        return emailLogRepository.findAll(pageable).map(EmailLogResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmailLogResponse> getAllEmailLogs(Pageable pageable, String recipient, String status) {
        if (recipient != null && status != null) {
            return emailLogRepository.findByRecipientEmailContainingAndStatusOrderBySentAtDesc(
                            recipient, EmailLog.EmailStatus.valueOf(status.toUpperCase()), pageable)
                    .map(EmailLogResponse::fromEntity);
        } else if (recipient != null) {
            return emailLogRepository.findByRecipientEmailContainingOrderBySentAtDesc(recipient, pageable)
                    .map(EmailLogResponse::fromEntity);
        } else if (status != null) {
            return emailLogRepository.findByStatusOrderBySentAtDesc(
                            EmailLog.EmailStatus.valueOf(status.toUpperCase()), pageable)
                    .map(EmailLogResponse::fromEntity);
        } else {
            return emailLogRepository.findAllByOrderBySentAtDesc(pageable)
                    .map(EmailLogResponse::fromEntity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmailLogResponse> getEmailLogsByRecipient(String email, Pageable pageable) {
        return emailLogRepository.findByRecipientEmailOrderBySentAtDesc(email, pageable)
                .map(EmailLogResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailLogResponse getEmailLogById(Long id) {
        EmailLog emailLog = emailLogRepository.findById(id.intValue())
                .orElseThrow(() -> new RuntimeException("Email log not found"));
        return EmailLogResponse.fromEntity(emailLog);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmailLogResponse> getRecentEmailLogs(int limit) {
        return emailLogRepository.findTop10ByOrderBySentAtDesc()
                .stream()
                .limit(limit)
                .map(EmailLogResponse::fromEntity)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getEmailStats() {
        long totalEmails = emailLogRepository.count();
        long sentEmails = emailLogRepository.countByStatus(EmailLog.EmailStatus.sent);
        long failedEmails = emailLogRepository.countByStatus(EmailLog.EmailStatus.failed);

        return java.util.Map.of(
                "totalEmails", totalEmails,
                "sentEmails", sentEmails,
                "failedEmails", failedEmails,
                "successRate", totalEmails > 0 ? (double) sentEmails / totalEmails * 100 : 0
        );
    }

    @Override
    @Transactional
    public void deleteEmailLog(Long id) {
        emailLogRepository.deleteById(id.intValue());
    }

    @Override
    @Transactional
    public int cleanupOldEmailLogs(int daysOld) {
        return emailLogRepository.deleteBySentAtBefore(
                java.time.LocalDateTime.now().minusDays(daysOld));
    }

    @Override
    public Map<String, String> getEmailConfig() {
        return java.util.Map.of(
                "fromEmail", fromEmail,
                "fromName", "Makeup Booking System",
                "replyTo", "noreply@makeupbooking.com"
        );
    }
}