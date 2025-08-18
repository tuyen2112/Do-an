package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.EmailTemplate;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class EmailTemplateResponse {
    private Integer templateId;
    private String name;
    private String subject;
    private String body;
    private Instant createdAt;

    public static EmailTemplateResponse fromEntity(EmailTemplate template) {
        return EmailTemplateResponse.builder()
                .templateId(template.getId())
                .name(template.getName())
                .subject(template.getSubject())
                .body(template.getBody())
                .createdAt(template.getCreatedAt())
                .build();
    }
} 