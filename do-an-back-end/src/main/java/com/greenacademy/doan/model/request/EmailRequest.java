package com.greenacademy.doan.model.request;

import lombok.Data;

@Data
public class EmailRequest {
    private String subject;
    private String content;
}