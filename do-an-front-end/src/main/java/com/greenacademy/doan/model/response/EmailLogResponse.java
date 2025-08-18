package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.EmailLog;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class EmailLogResponse {
    private Integer emailLogId;
    private String recipientEmail;
    private String subject;
    private String status;
    private Instant sentAt;

    public static EmailLogResponse fromEntity(EmailLog emailLog) {
        return EmailLogResponse.builder()
                .emailLogId(emailLog.getId())
                .recipientEmail(emailLog.getRecipientEmail())
                .subject(emailLog.getSubject())
                .status(emailLog.getStatus().name()) // Chuyển enum sang String
                .sentAt(emailLog.getSentAt())
                .build();
    }
}