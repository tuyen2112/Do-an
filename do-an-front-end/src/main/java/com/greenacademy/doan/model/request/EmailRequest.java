package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailRequest {
    @NotBlank(message = "Tiêu đề email không được để trống")
    private String subject;
    
    @NotBlank(message = "Nội dung email không được để trống")
    private String content;
} 