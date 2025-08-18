package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.EmailTemplateRequest;
import com.greenacademy.doan.model.response.EmailTemplateResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailTemplateService {
    Page<EmailTemplateResponse> getAllEmailTemplates(Pageable pageable);
    EmailTemplateResponse getEmailTemplateById(Integer id);
    EmailTemplateResponse createEmailTemplate(EmailTemplateRequest request);
    EmailTemplateResponse updateEmailTemplate(Integer id, EmailTemplateRequest request);
    void deleteEmailTemplate(Integer id);
} 