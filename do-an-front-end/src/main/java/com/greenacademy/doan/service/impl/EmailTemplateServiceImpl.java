package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.EmailTemplate;
import com.greenacademy.doan.model.request.EmailTemplateRequest;
import com.greenacademy.doan.model.response.EmailTemplateResponse;
import com.greenacademy.doan.repository.EmailTemplateRepository;
import com.greenacademy.doan.service.EmailTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmailTemplateServiceImpl implements EmailTemplateService {

    private final EmailTemplateRepository emailTemplateRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<EmailTemplateResponse> getAllEmailTemplates(Pageable pageable) {
        return emailTemplateRepository.findAll(pageable).map(EmailTemplateResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailTemplateResponse getEmailTemplateById(Integer id) {
        EmailTemplate template = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Email template not found"));
        return EmailTemplateResponse.fromEntity(template);
    }

    @Override
    public EmailTemplateResponse createEmailTemplate(EmailTemplateRequest request) {
        EmailTemplate template = new EmailTemplate();
        template.setName(request.getName());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        
        EmailTemplate savedTemplate = emailTemplateRepository.save(template);
        return EmailTemplateResponse.fromEntity(savedTemplate);
    }

    @Override
    public EmailTemplateResponse updateEmailTemplate(Integer id, EmailTemplateRequest request) {
        EmailTemplate template = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Email template not found"));
        
        template.setName(request.getName());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        
        EmailTemplate updatedTemplate = emailTemplateRepository.save(template);
        return EmailTemplateResponse.fromEntity(updatedTemplate);
    }

    @Override
    public void deleteEmailTemplate(Integer id) {
        if (!emailTemplateRepository.existsById(id)) {
            throw new RuntimeException("Email template not found");
        }
        emailTemplateRepository.deleteById(id);
    }
} 