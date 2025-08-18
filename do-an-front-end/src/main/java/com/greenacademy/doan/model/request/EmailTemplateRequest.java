package com.greenacademy.doan.model.request;

import lombok.Data;

@Data
public class EmailTemplateRequest {
    private String name;
    private String subject;
    private String body;
} 